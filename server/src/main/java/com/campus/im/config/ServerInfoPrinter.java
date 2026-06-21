package com.campus.im.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

/**
 * 服务器信息打印器
 * <p>
 * 服务器启动后自动打印局域网IP地址和端口信息，方便告知其他同学连接。
 * </p>
 * <p>
 * 负责人：刘晨阳
 * </p>
 *
 * @author 刘晨阳
 * @since 1.0.0
 */
@Component
public class ServerInfoPrinter implements ApplicationListener<WebServerInitializedEvent> {

    @Value("${netty.port}")
    private int nettyPort;

    @Value("${netty.ws-path}")
    private String wsPath;

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        String localIP = getLocalIP();
        System.out.println();
        System.out.println("========================================");
        System.out.println("  校园IM系统 - 服务器启动成功");
        System.out.println("========================================");
        System.out.println("  局域网IP地址: " + localIP);
        System.out.println("  WebSocket地址: ws://" + localIP + ":" + nettyPort + wsPath);
        System.out.println("  HTTP地址:     http://" + localIP + ":" + event.getWebServer().getPort());
        System.out.println("========================================");
        System.out.println("  请将以上地址告知同学，填入客户端配置");
        System.out.println("========================================");
        System.out.println();
    }

    /**
     * 获取本机局域网IP地址
     *
     * @return IP 地址
     */
    private String getLocalIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    String ip = addr.getHostAddress();
                    // 过滤 IPv6 地址，只保留 IPv4 且非回环地址
                    if (ip.contains(".") && !ip.equals("127.0.0.1")) {
                        return ip;
                    }
                }
            }
        } catch (SocketException e) {
            // 忽略异常
        }
        return "127.0.0.1";
    }
}
