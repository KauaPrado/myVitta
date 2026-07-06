package estudo.api.myvitta.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "myvitta.exchange";
    
    public static final String QUEUE_EXAMES = "myvitta.exames.queue";
    public static final String QUEUE_CONSULTAS = "myvitta.consultas.queue";
    public static final String QUEUE_STATUS = "myvitta.consultas.status.queue";

    public static final String ROUTING_EXAME_REGISTRADO = "exame.registrado";
    public static final String ROUTING_CONSULTA_AGENDADA = "consulta.agendada";
    public static final String ROUTING_CONSULTA_CONFIRMADA = "consulta.confirmada";
    public static final String ROUTING_CONSULTA_CANCELADA = "consulta.cancelada";

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue examesQueue() {
        return QueueBuilder.durable(QUEUE_EXAMES).build();
    }

    @Bean
    public Queue consultasQueue() {
        return QueueBuilder.durable(QUEUE_CONSULTAS).build();
    }

    @Bean
    public Queue consultasStatusQueue() {
        return QueueBuilder.durable(QUEUE_STATUS).build();
    }

    @Bean
    public Binding bindingExameRegistrado(Queue examesQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(examesQueue).to(directExchange).with(ROUTING_EXAME_REGISTRADO);
    }

    @Bean
    public Binding bindingConsultaAgendada(Queue consultasQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(consultasQueue).to(directExchange).with(ROUTING_CONSULTA_AGENDADA);
    }

    @Bean
    public Binding bindingConsultaConfirmada(Queue consultasStatusQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(consultasStatusQueue).to(directExchange).with(ROUTING_CONSULTA_CONFIRMADA);
    }

    @Bean
    public Binding bindingConsultaCancelada(Queue consultasStatusQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(consultasStatusQueue).to(directExchange).with(ROUTING_CONSULTA_CANCELADA);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
