package com.campus.im.mq;

import com.campus.im.config.RabbitMQConfig;
import com.campus.im.entity.OfflineMessage;
import com.campus.im.netty.OnlineManager;
import com.campus.im.protocol.JsonUtil;
import com.campus.im.protocol.Message;
import com.campus.im.protocol.MessageType;
import com.campus.im.service.OfflineMessageService;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 离线消息消费者
 * <p>
 * 监听 RabbitMQ 离线消息队列，当有消息到达时进行处理。
 * 如果用户已上线，则通过 WebSocket 推送消息；如果仍离线，则保持持久化。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Component
public class OfflineMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(OfflineMessageConsumer.class);

    @Resource
    private OnlineManager onlineManager;

    @Resource
    private OfflineMessageService offlineMessageService;

    /**
     * 消费离线消息
     * <p>
     * 当 RabbitMQ 队列中有消息到达时触发。如果用户在线则推送，否则记录日志。
     * </p>
     *
     * @param messageJson 消息JSON字符串
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_OFFLINE)
    public void consumeOfflineMessage(String messageJson) {
        try {
            OfflineMessage offlineMessage = JsonUtil.fromJson(messageJson, OfflineMessage.class);
            if (offlineMessage == null) {
                log.warn("消费离线消息失败：消息解析为空");
                return;
            }

            String userId = String.valueOf(offlineMessage.getUserId());
            log.info("消费离线消息: userId={}, msgId={}", userId, offlineMessage.getMsgId());

            // 检查用户是否已上线
            if (onlineManager.isOnline(userId)) {
                // 用户在线，通过 WebSocket 推送
                Channel channel = onlineManager.getChannel(userId);
                if (channel != null && channel.isActive()) {
                    Message wsMsg = Message.of(MessageType.OFFLINE_MSG.name(),
                            String.valueOf(offlineMessage.getFromUserId()),
                            userId,
                            offlineMessage.getContent(),
                            offlineMessage.getMsgId());
                    channel.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(wsMsg)));
                    log.info("离线消息已推送给在线用户: userId={}", userId);
                }
            } else {
                // 用户仍离线，消息已在数据库持久化，无需额外处理
                log.debug("用户仍离线，消息已持久化: userId={}", userId);
            }
        } catch (Exception e) {
            log.error("消费离线消息异常", e);
        }
    }

    /**
     * 用户上线时推送所有离线消息
     * <p>
     * 此方法可由 WebSocket 登录处理器调用，主动从数据库查询并推送离线消息。
     * 与 RabbitMQ 消费者配合，确保消息不丢失。
     * </p>
     *
     * @param userId 用户ID
     */
    public void pushOfflineMessagesOnLogin(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            List<OfflineMessage> messages = offlineMessageService.getOfflineMessages(userId);
            if (messages == null || messages.isEmpty()) {
                return;
            }

            String userIdStr = String.valueOf(userId);
            Channel channel = onlineManager.getChannel(userIdStr);
            if (channel == null || !channel.isActive()) {
                log.warn("用户 {} 的 Channel 不可用，无法推送离线消息", userIdStr);
                return;
            }

            int pushedCount = 0;
            for (OfflineMessage om : messages) {
                Message wsMsg = Message.of(MessageType.OFFLINE_MSG.name(),
                        String.valueOf(om.getFromUserId()),
                        userIdStr,
                        om.getContent(),
                        om.getMsgId());
                channel.writeAndFlush(new TextWebSocketFrame(JsonUtil.toJson(wsMsg)));
                pushedCount++;
            }

            // 推送完成后删除离线消息
            List<Long> ids = messages.stream().map(OfflineMessage::getId).toList();
            offlineMessageService.deleteOfflineMessages(ids);

            log.info("用户 {} 上线，已推送 {} 条离线消息", userIdStr, pushedCount);
        } catch (Exception e) {
            log.error("推送离线消息失败: userId={}", userId, e);
        }
    }
}
