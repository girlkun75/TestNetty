package com.girlkun.servergame;

import com.girlkun.io.Message;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import java.net.InetSocketAddress;

/**
 * Netty Connection - Adapter để tương thích với Connection interface của KryoNet
 * 
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class NettyConnection {
    
    public static final AttributeKey<Object> ATTACHMENT_KEY = AttributeKey.valueOf("attachment");
    
    private final Channel channel;
    
    public NettyConnection(Channel channel) {
        this.channel = channel;
    }
    
    public void sendTCP(Object object) {
        if (object instanceof Message) {
            channel.writeAndFlush(object);
        } else if (object instanceof com.girlkun.logic.server.io.DataNetwork) {
            com.girlkun.logic.server.io.DataNetwork dataNetwork = (com.girlkun.logic.server.io.DataNetwork) object;
            Message message = new Message(dataNetwork.cmd, dataNetwork.data);
            channel.writeAndFlush(message);
        }
    }
    
    public void sendUDP(Object object) {
        sendTCP(object);
    }
    
    public void close() {
        channel.close();
    }
    
    public InetSocketAddress getRemoteAddressTCP() {
        return (InetSocketAddress) channel.remoteAddress();
    }
    
    public Object getObjectRepresent() {
        return channel.attr(ATTACHMENT_KEY).get();
    }
    
    public void setObjectRepresent(Object object) {
        channel.attr(ATTACHMENT_KEY).set(object);
    }
    
    public boolean isConnected() {
        return channel.isActive();
    }
    
    public Channel getChannel() {
        return channel;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        NettyConnection that = (NettyConnection) obj;
        return channel.equals(that.channel);
    }
    
    @Override
    public int hashCode() {
        return channel.hashCode();
    }
}
