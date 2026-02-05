package com.girlkun.servergame;

import com.girlkun.io.Message;
import com.girlkun.logic.models.player.Player;
import com.girlkun.logic.repositories.PlayerRepo;
import com.girlkun.logic.server.io.DataNetwork;
import com.girlkun.logic.server.io.TempDataClient;
import com.girlkun.logic.server.workers.PoolExecutor;
import com.girlkun.logic.services.AuthenticationService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
@Sharable
public class ServerListener extends ChannelInboundHandlerAdapter {

    private final ServerGame serverGame;
    private final ExecutorService executorDisconnected = Executors.newFixedThreadPool(20);

    public ServerListener(ServerGame serverGame) {
        this.serverGame = serverGame;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        // Tương đương với connected() trong KryoNet
        super.channelActive(ctx);
        
        try {
            String ip = getRemoteAddress(ctx);
            if (IpManager.isBanned(ip) || this.serverGame.isClosed() || IpManager.count(ip) >= Manager.gI().maxConnectPerIp) {
                ctx.close();
                return;
            }
            
            // Tạo TempDataClient và attach vào channel
            TempDataClient tempDataClient = new TempDataClient(ip);
            ctx.channel().attr(NettyConnection.ATTACHMENT_KEY).set(tempDataClient);
            
            // Thêm connection vào ClientManager
            NettyConnection connection = new NettyConnection(ctx.channel());
            ClientManager.addConnection(connection);
            IpManager.addCountIp(ip);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        // Tương đương với received() trong KryoNet
        try {
            if (!(msg instanceof Message)) {
                return;
            }
            
            Message message = (Message) msg;
            String ip = getRemoteAddress(ctx);
            
            // Lấy TempDataClient hoặc Player từ attachment
            TempDataClient tempDataClient = null;
            Object attachment = ctx.channel().attr(NettyConnection.ATTACHMENT_KEY).get();
            
            if (attachment instanceof TempDataClient) {
                tempDataClient = (TempDataClient) attachment;
            } else if (attachment instanceof Player) {
                Player player = (Player) attachment;
                tempDataClient = player.dataClient;
            }
            
            if (tempDataClient != null) {
                if (tempDataClient.executor.getQueue().size() > 100) {
                    return;
                }
                
                // Xử lý message trong executor (giống logic cũ)
                tempDataClient.executor.execute(() -> {
                    try {
                        NettyConnection connection = new NettyConnection(ctx.channel());
                        // Convert Message sang NetworkMessage để tương thích với Controller
                        com.girlkun.network.io.Message networkMessage = 
                                new com.girlkun.network.io.Message(message.getCommand(), message.getData());
                        Controller.gI().onMessage(connection, networkMessage);
                    } catch (Exception e) {
                        ServerLog.gI().logException(e, ServerListener.class, "Lỗi xử lý message");
                    }
                });
            }
        } catch (Exception e) {
            ServerLog.gI().logException(e, ServerListener.class, "Lỗi nhận dữ liệu từ client");
        } finally {
            // Cleanup message
            if (msg instanceof Message) {
                ((Message) msg).dispose();
            }
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        // Tương đương với disconnected() trong KryoNet
        super.channelInactive(ctx);
        
        executorDisconnected.submit(() -> {
            handleDisconnected(ctx);
        });
    }

    private void handleDisconnected(ChannelHandlerContext ctx) {
        String ip = null;
        try {
            Object attachment = ctx.channel().attr(NettyConnection.ATTACHMENT_KEY).get();
            
            if (attachment instanceof Player) {
                Player player = (Player) attachment;
                player.locker.await();
                PlayerRepo.savePlayer(player);
                ClientManager.removePlayer(player);
                AuthenticationService.gI().logout(player);
                PoolExecutor.free(player.dataClient.executor);
                ip = player.dataClient.ip;
                player.dispose();
            } else if (attachment instanceof TempDataClient) {
                TempDataClient dataClient = (TempDataClient) attachment;
                ip = dataClient.ip;
                PoolExecutor.free(dataClient.executor);
                dataClient.dispose();
            }
        } catch (Exception e) {
            e.printStackTrace();
            ServerLog.gI().logException(e, ServerListener.class, "Lỗi disconnected");
        } finally {
            NettyConnection connection = new NettyConnection(ctx.channel());
            ClientManager.removeConnection(connection);
            IpManager.subCountIp(ip);
            ctx.channel().attr(NettyConnection.ATTACHMENT_KEY).set(null);
            ctx.close();
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        ServerLog.gI().logException(cause, ServerListener.class, "Exception trong channel");
        ctx.close();
    }

    /**
     * Lấy IP address từ ChannelHandlerContext
     */
    private String getRemoteAddress(ChannelHandlerContext ctx) {
        InetSocketAddress addr = (InetSocketAddress) ctx.channel().remoteAddress();
        return addr != null ? addr.getHostString() : "unknown";
    }
}

/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
