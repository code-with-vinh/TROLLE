package mss.kanban.notificationservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ topology cho notification-service.
 *
 * <p>Bám theo convention của realtime-service: cùng exchange topic {@code kanban.topic},
 * nhưng queue mang suffix {@code .notification}. Notification chỉ bind 2 routing key cần ghi
 * thông báo + gửi email: {@code task.assigned} và {@code task.mentioned}
 * (task.created / task.moved chỉ realtime quan tâm).
 *
 * <p><strong>Xử lý lỗi.</strong> Mỗi queue có một dead-letter queue đi kèm. Listener thử lại
 * tối đa {@code MAX_ATTEMPTS} lần với backoff luỹ thừa; hết lượt thì message bị reject
 * <em>không requeue</em> nên rơi sang DLQ thay vì quay vòng vô hạn. Nhờ vậy một message hỏng
 * không chặn cả queue, và vẫn được giữ lại để điều tra.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "kanban.topic";
    public static final String BOARD_EVENTS_EXCHANGE = "kanban.board.events";
    /** Nơi nhận mọi message đã hết lượt thử lại. */
    public static final String DLX_NAME = "kanban.notification.dlx";

    public static final String QUEUE_TASK_ASSIGNED  = "task.assigned.notification";
    public static final String QUEUE_TASK_MENTIONED = "task.mentioned.notification";
    public static final String QUEUE_BOARD_INVITATION = "board.invitation.notification";

    public static final String DLQ_TASK_ASSIGNED  = QUEUE_TASK_ASSIGNED + ".dlq";
    public static final String DLQ_TASK_MENTIONED = QUEUE_TASK_MENTIONED + ".dlq";
    public static final String DLQ_BOARD_INVITATION = QUEUE_BOARD_INVITATION + ".dlq";

    public static final String ROUTING_TASK_ASSIGNED  = "task.assigned";
    public static final String ROUTING_TASK_MENTIONED = "task.mentioned";
    public static final String ROUTING_BOARD_INVITATION = "board.invitation.created";

    private static final int MAX_ATTEMPTS = 3;
    private static final long INITIAL_BACKOFF_MS = 1_000L;
    private static final double BACKOFF_MULTIPLIER = 2.0;
    private static final long MAX_BACKOFF_MS = 10_000L;

    // ── Exchanges ──────────────────────────────────────────────────────────────

    @Bean
    public TopicExchange kanbanExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public TopicExchange boardExchange() {
        return new TopicExchange(BOARD_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange notificationDlx() {
        return new DirectExchange(DLX_NAME, true, false);
    }

    // ── Work queues (mỗi queue dead-letter sang DLQ riêng) ─────────────────────

    private static Queue durableWithDlq(String name, String dlqRoutingKey) {
        return QueueBuilder.durable(name)
                .deadLetterExchange(DLX_NAME)
                .deadLetterRoutingKey(dlqRoutingKey)
                .build();
    }

    @Bean
    public Queue taskAssignedQueue() {
        return durableWithDlq(QUEUE_TASK_ASSIGNED, DLQ_TASK_ASSIGNED);
    }

    @Bean
    public Queue taskMentionedQueue() {
        return durableWithDlq(QUEUE_TASK_MENTIONED, DLQ_TASK_MENTIONED);
    }

    @Bean
    public Queue boardInvitationQueue() {
        return durableWithDlq(QUEUE_BOARD_INVITATION, DLQ_BOARD_INVITATION);
    }

    // ── Dead-letter queues ─────────────────────────────────────────────────────

    @Bean
    public Queue taskAssignedDlq() {
        return QueueBuilder.durable(DLQ_TASK_ASSIGNED).build();
    }

    @Bean
    public Queue taskMentionedDlq() {
        return QueueBuilder.durable(DLQ_TASK_MENTIONED).build();
    }

    @Bean
    public Queue boardInvitationDlq() {
        return QueueBuilder.durable(DLQ_BOARD_INVITATION).build();
    }

    // ── Bindings ───────────────────────────────────────────────────────────────

    @Bean
    public Binding bindingTaskAssigned(
            @Qualifier("taskAssignedQueue") Queue taskAssignedQueue,
            TopicExchange kanbanExchange
    ) {
        return BindingBuilder.bind(taskAssignedQueue).to(kanbanExchange).with(ROUTING_TASK_ASSIGNED);
    }

    @Bean
    public Binding bindingTaskMentioned(
            @Qualifier("taskMentionedQueue") Queue taskMentionedQueue,
            TopicExchange kanbanExchange
    ) {
        return BindingBuilder.bind(taskMentionedQueue).to(kanbanExchange).with(ROUTING_TASK_MENTIONED);
    }

    @Bean
    public Binding bindingBoardInvitation(
            @Qualifier("boardInvitationQueue") Queue boardInvitationQueue,
            @Qualifier("boardExchange") TopicExchange boardExchange
    ) {
        return BindingBuilder.bind(boardInvitationQueue).to(boardExchange).with(ROUTING_BOARD_INVITATION);
    }

    @Bean
    public Binding bindingTaskAssignedDlq(
            @Qualifier("taskAssignedDlq") Queue taskAssignedDlq, DirectExchange notificationDlx) {
        return BindingBuilder.bind(taskAssignedDlq).to(notificationDlx).with(DLQ_TASK_ASSIGNED);
    }

    @Bean
    public Binding bindingTaskMentionedDlq(
            @Qualifier("taskMentionedDlq") Queue taskMentionedDlq, DirectExchange notificationDlx) {
        return BindingBuilder.bind(taskMentionedDlq).to(notificationDlx).with(DLQ_TASK_MENTIONED);
    }

    @Bean
    public Binding bindingBoardInvitationDlq(
            @Qualifier("boardInvitationDlq") Queue boardInvitationDlq, DirectExchange notificationDlx) {
        return BindingBuilder.bind(boardInvitationDlq).to(notificationDlx).with(DLQ_BOARD_INVITATION);
    }

    // ── Converter / template / listener ────────────────────────────────────────

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }

    /**
     * Thay factory mặc định của Boot, nên phải tự set JSON converter — thiếu nó thì
     * payload sự kiện có kiểu sẽ về dạng byte thô và listener không nhận được.
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        // Reject thay vì requeue, để message hết lượt thử rơi sang DLX.
        factory.setDefaultRequeueRejected(false);
        factory.setAdviceChain(RetryInterceptorBuilder.stateless()
                .maxAttempts(MAX_ATTEMPTS)
                .backOffOptions(INITIAL_BACKOFF_MS, BACKOFF_MULTIPLIER, MAX_BACKOFF_MS)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build());
        return factory;
    }
}
