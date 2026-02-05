package com.girlkun.test;

import com.girlkun.io.MessageDecoder;
import com.girlkun.io.MessageEncoder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.concurrent.TimeUnit;

/**
 * High Performance Netty Server được tối ưu cho tải lớn
 * 
 * Tối ưu hóa:
 * - EventLoopGroup với số thread tối ưu (CPU cores * 2)
 * - ByteBuf pooling (mặc định Netty)
 * - SO_REUSEADDR và SO_BACKLOG
 * - TCP_NODELAY để giảm latency
 * - SO_KEEPALIVE để duy trì kết nối
 * - Buffer sizes tối ưu
 * - IdleStateHandler để detect và đóng kết nối idle
 * 
 * @author ❤Girlkun75 nèk❤
 * @copyright ❤Trần Lại 752❤
 */
public class HighPerformanceNettyServer {
    
    private final int port;
    private final int bossThreads;
    private final int workerThreads;
    
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel serverChannel;
    
    public HighPerformanceNettyServer(int port) {
        this(port, 1, Runtime.getRuntime().availableProcessors() * 2);
    }
    
    public HighPerformanceNettyServer(int port, int bossThreads, int workerThreads) {
        this.port = port;
        this.bossThreads = bossThreads;
        this.workerThreads = workerThreads;
    }
    
    public void start() throws Exception {
        // Boss group: xử lý accept connections (thường chỉ cần 1 thread)
        bossGroup = new NioEventLoopGroup(bossThreads);
        
        // Worker group: xử lý I/O operations (số thread = CPU cores * 2)
        workerGroup = new NioEventLoopGroup(workerThreads);
        
        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .handler(new LoggingHandler(LogLevel.INFO))
                    
                    // Tối ưu socket options - buffer cho gói tin tối đa 500KB
                    .option(ChannelOption.SO_BACKLOG, 1024) // Số kết nối chờ accept
                    .option(ChannelOption.SO_REUSEADDR, true) // Tái sử dụng address
                    .option(ChannelOption.SO_RCVBUF, 512 * 1024) // Receive buffer 512KB (>= 500KB packet)
                    .option(ChannelOption.SO_SNDBUF, 512 * 1024) // Send buffer 512KB
                    
                    // Tối ưu child channel options để giảm latency
                    .childOption(ChannelOption.SO_KEEPALIVE, true) // Keep alive
                    .childOption(ChannelOption.TCP_NODELAY, true) // Tắt Nagle's Algorithm - gửi ngay không đợi (giảm latency)
                    .childOption(ChannelOption.SO_RCVBUF, 512 * 1024) // 512KB cho gói 500KB
                    .childOption(ChannelOption.SO_SNDBUF, 512 * 1024)
                    .childOption(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT) // Sử dụng pooled buffers
                    .childOption(ChannelOption.WRITE_BUFFER_WATER_MARK, 
                            new WriteBufferWaterMark(256 * 1024, 512 * 1024)) // Flow control: 256KB low, 512KB high
                    .childOption(ChannelOption.SO_LINGER, 0) // Đóng ngay khi close (không đợi)
                    .childOption(ChannelOption.AUTO_READ, true) // Tự động đọc dữ liệu mới (giảm latency)
                    
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline p = ch.pipeline();
                            
                            // IdleStateHandler: đóng kết nối idle sau 60 giây không hoạt động
                            p.addLast(new IdleStateHandler(60, 0, 0, TimeUnit.SECONDS));
                            
                            // Message decoder và encoder
                            p.addLast(new MessageDecoder());
                            p.addLast(new MessageEncoder());
                            
                            // Handler để xử lý idle events
                            p.addLast(new ChannelInboundHandlerAdapter() {
                                @Override
                                public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
                                    if (evt instanceof IdleStateEvent) {
                                        System.out.println("Closing idle connection: " + ctx.channel().remoteAddress());
                                        ctx.close();
                                    }
                                }
                            });
                            
                            // Business logic handler
                            p.addLast(new MessageHandler());
                        }
                    });
            
            // Bind và start server
            ChannelFuture f = b.bind(port).sync();
            serverChannel = f.channel();
            
            System.out.println("========================================");
            System.out.println("High Performance Netty Server Started!");
            System.out.println("Port: " + port);
            System.out.println("Boss Threads: " + bossThreads);
            System.out.println("Worker Threads: " + workerThreads);
            System.out.println("CPU Cores: " + Runtime.getRuntime().availableProcessors());
            System.out.println("========================================");
            
            // Shutdown hook để graceful shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutdown requested, shutting down gracefully...");
                shutdown();
            }));
            
            // Đợi server channel đóng
            f.channel().closeFuture().sync();
        } finally {
            shutdown();
        }
    }
    
    public void shutdown() {
        if (serverChannel != null) {
            serverChannel.close();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
    }
    
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8007;
        int bossThreads = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        int workerThreads = args.length > 2 ? Integer.parseInt(args[2]) : Runtime.getRuntime().availableProcessors() * 2;
        
        HighPerformanceNettyServer server = new HighPerformanceNettyServer(port, bossThreads, workerThreads);
        server.start();
    }
}
