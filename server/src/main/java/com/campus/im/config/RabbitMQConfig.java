package com.campus.im.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置类
 * <p>
 * 定义离线消息队列、交换机和绑定关系。
 * 使用 Topic Exchange 实现按用户ID路由的离线消息队列。
 * </p>
 * <p>
 * 负责人：杜一鸣
 * </p>
 *
 * @author 杜一鸣
 * @since 1.0.0
 */
@Configuration
public class RabbitMQConfig {

    /** 离线消息交换机 */
    public static final String EXCHANGE_OFFLINE = "exchange.offline";

    /** 离线消息队列 */
    public static final String QUEUE_OFFLINE = "queue.offline";

    /** 离线消息路由键前缀 */
    public static final String ROUTING_KEY_OFFLINE_PREFIX = "offline.user.";

    /**
     * 定义 Topic 交换机
     *
     * @return 交换机
     */
    @Bean
    public TopicExchange offlineExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_OFFLINE)
                .durable(true)
                .build();
    }

    /**
     * 定义离线消息队列
     *
     * @return 队列
     */
    @Bean
    public Queue offlineQueue() {
        return QueueBuilder.durable(QUEUE_OFFLINE).build();
    }

    /**
     * 绑定队列到交换机
     *
     * @return 绑定关系
     */
    @Bean
    public Binding offlineBinding() {
        return BindingBuilder.bind(offlineQueue())
                .to(offlineExchange())
                .with("offline.user.#");
    }
}
