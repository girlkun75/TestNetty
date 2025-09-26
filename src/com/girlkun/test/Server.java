package com.girlkun.test;

/**
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
/*
 * Netty Echo Server (single-file runnable)
 * - Lắng nghe TCP trên port mặc định 8007 (configurable bằng argument)
 * - Dùng LineBasedFrameDecoder + StringDecoder/StringEncoder để xử lý message theo dòng (tốt cho test bằng telnet)
 * - Có LoggingHandler để debug
 * - Hỗ trợ SSL (bật bằng --ssl true) với self-signed certificate (demo)
 *
 * Cách chạy (Maven):
 * 1) Thêm dependency Netty (pom.xml):
 *    <dependency>
 *      <groupId>io.netty</groupId>
 *      <artifactId>netty-all</artifactId>
 *      <version>4.1.XX.Final</version>
 *    </dependency>
 * 2) Biên dịch và chạy:
 *    mvn compile
 *    mvn exec:java -Dexec.mainClass=NettyEchoServer -Dexec.args="8007"
 *
 * Hoặc chạy từ IDE: chạy class NettyEchoServer với argport (ví dụ 8007) và tùy chọn --ssl true
 */
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.bytes.ByteArrayDecoder;
import io.netty.handler.codec.bytes.ByteArrayEncoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

import java.util.concurrent.TimeUnit;

public class Server {

    private final int port;

    public Server(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .handler(new LoggingHandler(LogLevel.INFO)) // logs accept events
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline p = ch.pipeline();
                            // Frame by lines (so client send with newline)
                            p.addLast(new LineBasedFrameDecoder(8192));
                            p.addLast(new ByteArrayDecoder());
                            p.addLast(new ByteArrayEncoder());
                            p.addLast(new LoggingHandler(LogLevel.DEBUG));
                            p.addLast(new Handler());
                        }
                    });

            ChannelFuture f = b.bind(port).sync();
            System.out.println("Netty Echo Server started and listening on port " + port);

            // Add shutdown hook for graceful shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutdown requested, shutting down event loops...");
                bossGroup.shutdownGracefully();
                workerGroup.shutdownGracefully();
                try {
                    TimeUnit.SECONDS.sleep(1);
                } catch (InterruptedException ignored) {
                }
            }));

            f.channel().closeFuture().sync();
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    public static void main(String[] args) throws Exception {
        int port = 8007;
        new Server(port).start();
    }
}

class Handler extends SimpleChannelInboundHandler<byte[]> {

    @Override
    protected void channelRead0(ChannelHandlerContext chc, byte[] i) throws Exception {
        System.out.println(new String(i));
        chc.writeAndFlush(i);
    }

}
/**
 * Vui lòng không sao chép mã nguồn này dưới mọi hình thức. Hãy tôn trọng tác
 * giả của mã nguồn này. Xin cảm ơn! - Girlkun75
 */
