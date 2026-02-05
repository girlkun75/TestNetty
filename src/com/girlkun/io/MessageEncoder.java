package com.girlkun.io;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

/**
 * Encoder để encode Message packets thành ByteBuf
 * Format: [Command: 1 byte][Data Length: 4 bytes][Data: variable]
 * 
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class MessageEncoder extends MessageToByteEncoder<Message> {
    
    @Override
    protected void encode(ChannelHandlerContext ctx, Message msg, ByteBuf out) throws Exception {
        byte[] data = msg.getData();
        int dataLength = data != null ? data.length : 0;
        
        // Ghi command (1 byte)
        out.writeByte(msg.getCommand());
        
        // Ghi data length (4 bytes, big-endian)
        out.writeInt(dataLength);
        
        // Ghi data nếu có
        if (dataLength > 0) {
            out.writeBytes(data);
        }
    }
}
