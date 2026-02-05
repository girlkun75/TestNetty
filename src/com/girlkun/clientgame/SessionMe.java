package com.puzzle.io;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.puzzle.girlkun.GameContext;
import com.puzzle.girlkun.MyGame;
import com.puzzle.girlkun.Setting;
import com.girlkun.network.io.IMessage;
import com.girlkun.network.io.Message;
import com.puzzle.girlkun.screens.ui.TypePanel;
import com.puzzle.io.handle.Service;

/**
 * @author ❤Girlkun75❤
 * @copyright ❤Trần Lại❤
 */
public class SessionMe {

    //host android:10.0.2.2

    public static boolean CONNECTED;
    public static boolean CONNECTING;

    private Client client;

    public boolean isConnected() {
        return this.client != null && this.client.isConnected();
    }

    public synchronized void tryToConnect() {
        if (CONNECTING) {
            return;
        }
        CONNECTING = true;
        try {
            this.client = new Client(512000, 512000);
            this.client.start();
            this.client.getKryo().register(ChunkData.class, 71);
            this.client.getKryo().register(DataNetwork.class, 75);
            this.client.getKryo().register(byte[].class, 74);
            this.client.connect(1200, Setting.getServerHost(), Setting.getServerPort());
            this.client.addListener(new Listener() {
                @Override
                public void connected(Connection connection) {
                }

                @Override
                public void received(Connection connection, Object object) {
                    if (object instanceof DataNetwork) {
                        DataNetwork data = (DataNetwork) object;
                        Controller.gI().onMessage(new Message(data.cmd, data.data));
                    } else if (object instanceof ChunkData) {
                        Controller.gI().onChunkData((ChunkData) object);
                    }
                }

                @Override
                public void disconnected(Connection connection) {
                    SessionMe.this.disconnected();
                }
            });
            this.connected();
            CONNECTING = false;
            CONNECTED = true;
        } catch (Exception e) {
            CONNECTING = false;
            this.errorConnectToServer();
        }
    }

    private void connected() {
        Service.gI().sendTypeClient();
        if (MyGame.I.getMainScreen().mainCanvas.getTypePanel() == TypePanel.DISCONNECTED_PANEL) {
            MyGame.I.getMainScreen().mainCanvas.showPanel(TypePanel.LOGIN_PANEL);
        }
    }

    private void errorConnectToServer() {
        this.scheduleReconnect(2000);
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                System.out.println("Có lỗi xảy ra khi kết nối tới máy chủ");
            }
        });
    }

    private void disconnected() {
        System.out.println("Mất kết nối");
        this.scheduleReconnect(1000);
        CONNECTED = false;
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                GameContext.clearData(true);
                MyGame.I.mainScreen();
                MyGame.I.getMainScreen().mainCanvas.showPanel(TypePanel.DISCONNECTED_PANEL);
            }
        });
    }

    public void sendMessage(IMessage msg) {
        if (!this.isConnected()) {
            return;
        }
        this.client.sendTCP(new DataNetwork(msg));
    }

    public void disconnect() {
        if (!this.isConnected()) {
            return;
        }
        this.client.stop();
    }

    private void scheduleReconnect(int delay) {
        Service.gI().connectToServer(delay);
    }
}

/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
