package com.girlkun.io;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.util.List;

/**
 * Decoder để decode Message packets từ ByteBuf
 * Format: [Command: 1 byte][Data Length: 4 bytes][Data: variable]
 * 
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class MessageDecoder extends ByteToMessageDecoder {
    
    /** Kích thước tối đa 1 gói tin (500KB) */
    public static final int MAX_PACKET_SIZE = 500 * 1024;
    
    private static final int HEADER_SIZE = 5; // 1 byte command + 4 bytes length
    
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // Cần ít nhất 5 bytes để đọc header
        if (in.readableBytes() < HEADER_SIZE) {
            return;
        }
        
        // Đánh dấu vị trí để có thể reset nếu không đủ dữ liệu
        in.markReaderIndex();
        
        // Đọc command (1 byte)
        byte command = in.readByte();
        
        // Đọc data length (4 bytes, big-endian)
        int dataLength = in.readInt();
        
        // Kiểm tra data length hợp lệ (tránh DoS) - max 500KB
        if (dataLength < 0 || dataLength > MAX_PACKET_SIZE) {
            in.resetReaderIndex();
            ctx.close();
            return;
        }
        
        // Kiểm tra xem có đủ dữ liệu không
        if (in.readableBytes() < dataLength) {
            // Chưa đủ dữ liệu, reset và đợi thêm
            in.resetReaderIndex();
            return;
        }
        
        // Đọc data
        byte[] data = new byte[dataLength];
        in.readBytes(data);
        
        // Tạo Message object và thêm vào output
        Message message = new Message(command, data);
        out.add(message);
    }
}
