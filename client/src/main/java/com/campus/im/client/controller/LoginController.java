package com.campus.im.client.controller;

import com.campus.im.client.network.ClientManager;
import com.campus.im.protocol.JsonUtil;
import com.campus.im.protocol.Result;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * 登录界面控制器
 * <p>
 * 处理用户登录、注册、服务器地址配置等交互逻辑。
 * </p>
 * <p>
 * 负责人：吕昊燃
 * </p>
 *
 * @author 吕昊燃
 * @since 1.0.0
 */
public class LoginController implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField serverAddressField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private Label statusLabel;

    /** 客户端管理器 */
    private ClientManager clientManager;

    /** 登录成功回调 */
    private LoginSuccessCallback callback;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 默认服务器地址
        serverAddressField.setText("127.0.0.1");

        // 回车键登录
        passwordField.setOnAction(e -> handleLogin());
    }

    /**
     * 处理登录按钮点击
     */
    @FXML
    private void handleLogin() {
        String serverAddr = serverAddressField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (serverAddr.isEmpty()) {
            showStatus("请输入服务器地址", true);
            return;
        }
        if (username.isEmpty()) {
            showStatus("请输入用户名", true);
            return;
        }
        if (password.isEmpty()) {
            showStatus("请输入密码", true);
            return;
        }

        // 禁用按钮
        setButtonsDisabled(true);
        showStatus("正在登录...", false);

        // 异步登录
        new Thread(() -> {
            try {
                String wsUrl = "ws://" + serverAddr + ":8080/ws/chat";
                String httpUrl = "http://" + serverAddr + ":8081";

                clientManager = new ClientManager(wsUrl, httpUrl);
                Result result = clientManager.login(username, password);

                Platform.runLater(() -> {
                    if (result.isSuccess()) {
                        showStatus("登录成功", false);
                        if (callback != null) {
                            callback.onLoginSuccess(clientManager);
                        }
                    } else {
                        showStatus(result.getMsg(), true);
                        setButtonsDisabled(false);
                    }
                });
            } catch (Exception e) {
                log.error("登录失败", e);
                Platform.runLater(() -> {
                    showStatus("登录失败: " + e.getMessage(), true);
                    setButtonsDisabled(false);
                });
            }
        }).start();
    }

    /**
     * 处理注册按钮点击
     */
    @FXML
    private void handleRegister() {
        String serverAddr = serverAddressField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (serverAddr.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showStatus("请填写所有字段", true);
            return;
        }

        setButtonsDisabled(true);
        showStatus("正在注册...", false);

        new Thread(() -> {
            try {
                String httpUrl = "http://" + serverAddr + ":8081";
                ClientManager tempManager = new ClientManager("", httpUrl);

                // 弹出输入昵称
                Platform.runLater(() -> {
                    TextInputDialog dialog = new TextInputDialog(username);
                    dialog.setTitle("注册");
                    dialog.setHeaderText("请输入昵称：");
                    dialog.setContentText("昵称：");

                    dialog.showAndWait().ifPresent(nickname -> {
                        new Thread(() -> {
                            Result result = tempManager.register(username, password, nickname);
                            Platform.runLater(() -> {
                                if (result.isSuccess()) {
                                    showStatus("注册成功，请登录", false);
                                } else {
                                    showStatus("注册失败: " + result.getMsg(), true);
                                }
                                setButtonsDisabled(false);
                            });
                        }).start();
                    });
                });
            } catch (Exception e) {
                log.error("注册失败", e);
                Platform.runLater(() -> {
                    showStatus("注册失败: " + e.getMessage(), true);
                    setButtonsDisabled(false);
                });
            }
        }).start();
    }

    /**
     * 显示状态信息
     *
     * @param msg    消息
     * @param isError 是否为错误
     */
    private void showStatus(String msg, boolean isError) {
        Platform.runLater(() -> {
            statusLabel.setText(msg);
            statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        });
    }

    /**
     * 禁用/启用按钮
     *
     * @param disabled 是否禁用
     */
    private void setButtonsDisabled(boolean disabled) {
        Platform.runLater(() -> {
            loginButton.setDisable(disabled);
            registerButton.setDisable(disabled);
        });
    }

    // ==================== 回调接口 ====================

    /**
     * 登录成功回调接口
     */
    public interface LoginSuccessCallback {
        /**
         * 登录成功回调
         *
         * @param clientManager 客户端管理器
         */
        void onLoginSuccess(ClientManager clientManager);
    }

    public void setCallback(LoginSuccessCallback callback) {
        this.callback = callback;
    }
}
