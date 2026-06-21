package com.campus.im.client;

import com.campus.im.client.controller.LoginController;
import com.campus.im.client.network.ClientManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 客户端启动类
 * <p>
 * JavaFX 应用入口，负责加载登录界面并启动客户端。
 * </p>
 * <p>
 * 负责人：吕昊燃
 * </p>
 *
 * @author 吕昊燃
 * @since 1.0.0
 */
public class ClientApplication extends Application {

    private static final Logger log = LoggerFactory.getLogger(ClientApplication.class);

    /** 主舞台 */
    private Stage primaryStage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        showLoginView();
    }

    /**
     * 显示登录界面
     *
     * @throws Exception 加载异常
     */
    private void showLoginView() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setCallback(clientManager -> {
            try {
                showMainView(clientManager);
            } catch (Exception e) {
                log.error("加载主界面失败", e);
            }
        });

        Scene scene = new Scene(root, 400, 350);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        primaryStage.setTitle("校园即时通信系统 - 登录");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        log.info("客户端启动成功");
    }

    /**
     * 显示主界面
     *
     * @param clientManager 客户端管理器
     * @throws Exception 加载异常
     */
    private void showMainView(ClientManager clientManager) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/main.fxml"));
        Parent root = loader.load();

        com.campus.im.client.controller.MainController mainController = loader.getController();
        mainController.initClient(clientManager);

        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        primaryStage.setTitle("校园即时通信系统 - " + clientManager.getCurrentUserNickname());
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();

        log.info("主界面加载成功");
    }
}
