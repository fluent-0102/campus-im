package com.campus.im.mq;

import com.campus.im.config.RabbitMQConfig;
import com.campus.im.entity.OfflineMessage;
import com.campus.im.protocol.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 离线消息生产者
 * <p>
 * 将离线消息发送到 RabbitMQ 队列，实现消息的异步处理和可靠投递。
 * 当目标用户离线时，消息会被持久化到队列，待用户上线后推送。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Component
public class OfflineMessageProducer {

    private static final Logger log = LoggerFactory.getLogger(OfflineMessageProducer.class);

    @Resource
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送离线消息到队列
     * <p>
     * 将离线消息发送到 RabbitMQ，路由键为 offline.user.{userId}。
     * 消息会被持久化存储，直到消费者处理。
     * </p>
     *
     * @param message 离线消息对象
     */
    public void sendOfflineMessage(OfflineMessage message) {
        if (message == null || message.getUserId() == null) {
            log.warn("离线消息为空或用户ID为空，跳过发送");
            return;
        }
        try {
            String routingKey = RabbitMQConfig.ROUTING_KEY_OFFLINE_PREFIX + message.getUserId();
            String messageJson = JsonUtil.toJson(message);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_OFFLINE,
                    routingKey,
                    messageJson
            );

            log.info("离线消息已发送到队列: userId={}, msgId={}", message.getUserId(), message.getMsgId());
        } catch (Exception e) {
            log.error("发送离线消息到RabbitMQ失败: userId={}", message.getUserId(), e);
        }
    }

    /**
     * 批量发送离线消息
     *
     * @param messages 离线消息列表
     */
    public void sendBatchOfflineMessage(java.util.List<OfflineMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        for (OfflineMessage msg : messages) {
            sendOfflineMessage(msg);
        }
        log.info("批量发送 {} 条离线消息", messages.size());
    }
}
