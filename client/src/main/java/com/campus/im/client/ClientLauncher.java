package com.campus.im.client;

/**
 * 客户端启动器
 * <p>
 * 独立的 main 入口类，不继承 Application，
 * 避免 IDEA 报错"缺少 JavaFX 运行时组件"。
 * </p>
 * <p>
 * 负责人：吕昊燃
 * </p>
 *
 * @author 吕昊燃
 * @since 1.0.0
 */
public class ClientLauncher {

    public static void main(String[] args) {
        ClientApplication.main(args);
    }
}
