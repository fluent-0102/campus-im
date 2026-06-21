package com.campus.im.netty;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * Netty WebSocket 服务器
 * <p>
 * 负责启动 Netty WebSocket 服务器，监听指定端口（默认 8080），
 * 处理客户端的 WebSocket 连接和消息通信。
 * </p>
 * <p>
 * 负责人：刘晨阳
 * </p>
 *
 * @author 刘晨阳
 * @since 1.0.0
 */
@Component
public class WebSocketServer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(WebSocketServer.class);

    @Value("${netty.port}")
    private int port;

    @Value("${netty.boss-threads}")
    private int bossThreads;

    @Value("${netty.worker-threads}")
    private int workerThreads;

    @Value("${netty.ws-path}")
    private String wsPath;

    @Value("${netty.reader-idle-time}")
    private int readerIdleTime;

    @Resource
    private WebSocketFrameHandler webSocketFrameHandler;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    @Override
    public void run(String... args) {
        start();
    }

    /**
     * 启动 Netty WebSocket 服务器
     */
    public void start() {
        bossGroup = new NioEventLoopGroup(bossThreads);
        workerGroup = new NioEventLoopGroup(workerThreads);

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline()
                                    // HTTP 编解码器
                                    .addLast(new HttpServerCodec())
                                    // 写大数据流支持
                                    .addLast(new ChunkedWriteHandler())
                                    // HTTP 聚合器，将多个 HTTP 消息合并为一个
                                    .addLast(new HttpObjectAggregator(64 * 1024))
                                    // 空闲检测：读超时 120 秒
                                    .addLast(new IdleStateHandler(readerIdleTime, 0, 0, TimeUnit.SECONDS))
                                    // WebSocket 协议处理器，处理握手和心跳
                                    .addLast(new WebSocketServerProtocolHandler(wsPath))
                                    // 自定义消息处理器
                                    .addLast(webSocketFrameHandler);
                        }
                    });

            ChannelFuture future = bootstrap.bind(port).sync();
            log.info("Netty WebSocket Server 启动成功，端口: {}，路径: {}", port, wsPath);

            // 异步关闭
            future.channel().closeFuture().addListener(future1 -> {
                if (bossGroup != null) bossGroup.shutdownGracefully();
                if (workerGroup != null) workerGroup.shutdownGracefully();
            });

        } catch (InterruptedException e) {
            log.error("Netty 服务器启动失败", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 关闭服务器
     */
    public void shutdown() {
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        log.info("Netty WebSocket Server 已关闭");
    }
}
