package com.girlkun.test;

import com.girlkun.io.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.ChannelHandler.Sharable;

/**
 * Handler để xử lý Message packets
 * 
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
@Sharable
public class MessageHandler extends SimpleChannelInboundHandler<Message> {
    
    private static long messageCount = 0;
    private static long lastStatsTime = System.currentTimeMillis();
    
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        try {
            // Xử lý message ở đây
            byte command = msg.getCommand();
            
            // Ví dụ: Echo lại message
            // Hoặc xử lý logic nghiệp vụ tùy theo command
            Message response = new Message(command);
            if (msg.reader() != null) {
                // Đọc dữ liệu từ message gốc và ghi vào response
                try {
                    while (msg.reader().available() > 0) {
                        byte b = msg.readByte();
                        response.writeByte(b);
                    }
                } catch (Exception e) {
                    // Đã đọc hết hoặc lỗi
                }
            }
            
            // Gửi response ngay lập tức (writeAndFlush = gửi + flush ngay để giảm latency)
            ctx.writeAndFlush(response);
            
            // Thống kê hiệu suất
            messageCount++;
            long now = System.currentTimeMillis();
            if (now - lastStatsTime >= 5000) { // Log mỗi 5 giây
                System.out.println("Messages processed: " + messageCount + " | Active connections: " + getActiveConnections());
                lastStatsTime = now;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Cleanup message để giải phóng bộ nhớ
            if (msg != null) {
                msg.dispose();
            }
        }
    }
    
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("Client connected: " + ctx.channel().remoteAddress());
        super.channelActive(ctx);
    }
    
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        System.out.println("Client disconnected: " + ctx.channel().remoteAddress());
        super.channelInactive(ctx);
    }
    
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        System.err.println("Exception in channel: " + ctx.channel().remoteAddress());
        cause.printStackTrace();
        ctx.close();
    }
    
    private int getActiveConnections() {
        // Có thể implement để đếm số kết nối active
        // Tạm thời return 0
        return 0;
    }
}
