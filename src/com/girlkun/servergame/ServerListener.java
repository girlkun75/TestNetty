package com.girlkun.servergame;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.girlkun.network.io.Message;
import com.girlkun.logic.models.player.Player;
import com.girlkun.logic.repositories.PlayerRepo;
import com.girlkun.logic.server.io.DataNetwork;
import com.girlkun.logic.server.io.TempDataClient;
import com.girlkun.logic.server.workers.PoolExecutor;
import com.girlkun.logic.services.AuthenticationService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class ServerListener extends Listener {

    private final ServerGame serverGame;
    private final ExecutorService executorDisconnected = Executors.newFixedThreadPool(20);

    public ServerListener(ServerGame serverGame) {
        this.serverGame = serverGame;
    }

    @Override
    public void connected(Connection connection) {
        super.connected(connection);
        try {
            String ip = connection.getRemoteAddressTCP().getHostString();
            if (IpManager.isBanned(ip) || this.serverGame.isClosed() || IpManager.count(ip) >= Manager.gI().maxConnectPerIp) {
                connection.close();
                return;
            }
            connection.setObjectRepresent(new TempDataClient(ip));
            ClientManager.addConnection(connection);
            IpManager.addCountIp(ip);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void received(final Connection connection, final Object object) {
        try {
            String ip = connection.getRemoteAddressTCP().getHostString();
            if (!(object instanceof DataNetwork)) {
                return;
            }
            DataNetwork dataNetwork = (DataNetwork) object;
            TempDataClient tempDataClient = null;
            Object o = connection.getObjectRepresent();
            if (o instanceof TempDataClient) {
                tempDataClient = (TempDataClient) o;
            } else if (o instanceof Player) {
                Player player = (Player) o;
                tempDataClient = player.dataClient;
            }
            if (tempDataClient != null) {
                if (tempDataClient.executor.getQueue().size() > 100) {
                    return;
                }
                tempDataClient.executor.execute(() -> {
                    Controller.gI().onMessage(connection, new Message(dataNetwork.cmd, dataNetwork.data));
                });
            }
        } catch (Exception e) {
            ServerLog.gI().logException(e, ServerListener.class, "Lỗi nhận dữ liệu từ client");
        }
    }

    @Override
    public void disconnected(final Connection connection) {
        this.executorDisconnected.submit(() -> {
            ServerListener.this.handleDisconnected(connection);
        });
    }

    private void handleDisconnected(Connection connection) {
        String ip = null;
        try {
            if (connection.getObjectRepresent() instanceof Player) {
                Player player = (Player) connection.getObjectRepresent();
                player.locker.await();
                PlayerRepo.savePlayer(player);
                ClientManager.removePlayer(player);
                AuthenticationService.gI().logout(player);
                PoolExecutor.free(player.dataClient.executor);
                ip = player.dataClient.ip;
                player.dispose();
            } else if (connection.getObjectRepresent() instanceof TempDataClient) {
                TempDataClient dataClient = (TempDataClient) connection.getObjectRepresent();
                ip = dataClient.ip;
                PoolExecutor.free(dataClient.executor);
                dataClient.dispose();
            }
        } catch (Exception e) {
            e.printStackTrace();
            ServerLog.gI().logException(e, ServerListener.class, "Lỗi disconnected");
        } finally {
            ClientManager.removeConnection(connection);
            IpManager.subCountIp(ip);
            connection.setObjectRepresent(null);
            connection.close();
        }
    }
}

/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
