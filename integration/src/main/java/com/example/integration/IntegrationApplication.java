package com.example.integration;

import org.jspecify.annotations.Nullable;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.amqp.dsl.Amqp;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.dsl.DirectChannelSpec;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageChannelSpec;
import org.springframework.integration.dsl.MessageChannels;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.file.transformer.FileToStringTransformer;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHeaders;

import java.io.File;

@SpringBootApplication
public class IntegrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntegrationApplication.class, args);
    }

    static final String AMQP_DESTINATION = "adoptions";

    static final String OBSERVABILITY_CHANNEL_NAME = "adoptionsChannel";

    @Bean
    Binding binding(Queue queue, Exchange exchange) {
        return BindingBuilder//
                .bind(queue)//
                .to(exchange)//
                .with(AMQP_DESTINATION)//
                .noargs();
    }

    @Bean
    Queue queue() {
        return QueueBuilder//
                .durable(AMQP_DESTINATION)//
                .build();
    }

    @Bean
    Exchange exchange() {
        return ExchangeBuilder
                .directExchange(AMQP_DESTINATION)
                .build();
    }

    @Bean
    IntegrationFlow inboundFileIntegrationFlow(
            AmqpTemplate template, @Qualifier(OBSERVABILITY_CHANNEL_NAME) MessageChannel channel,
            @Value("file://${HOME}/Desktop/adoptions") File inbound) {
        var files = Files //
                .inboundAdapter(inbound)//
                .autoCreateDirectory(true) ; //
        var amqp = Amqp.outboundAdapter(template) //
                .routingKey(AMQP_DESTINATION) //
                .exchangeName(AMQP_DESTINATION);
        return IntegrationFlow //
                .from(files, p ->p.poller( ps->ps.fixedDelay(1000)))//
                .transform(new FileToStringTransformer()) //
                .wireTap(channel) //
                .handle(amqp) //
                .get();
    }

    @Bean
    IntegrationFlow amqpInboundIntegrationFlow(ConnectionFactory connectionFactory) {
        var amqpInboundAdapter = Amqp.inboundAdapter(connectionFactory, AMQP_DESTINATION);
        return IntegrationFlow
                .from(amqpInboundAdapter)
                .handle(new GenericHandler<String>() {
                    @Override
                    public @Nullable Object handle(String payload, MessageHeaders headers) {
                        IO.println("LOGGING: good news! got the message: " + payload);
                        return null;
                    }
                })
                .get();
    }

    @Bean
    IntegrationFlow loggingIntegrationFlow(@Qualifier(OBSERVABILITY_CHANNEL_NAME) MessageChannel channel) {
        return IntegrationFlow
                .from(channel)
                .handle((payload, headers) -> {
                    IO.println("============================================================");
                    headers.forEach((k, v) -> IO.println(k + "::" + v));
                    IO.println(payload);
                    return null;
                }) //
                .get();
    }


    @Bean(OBSERVABILITY_CHANNEL_NAME)
    MessageChannelSpec<DirectChannelSpec, DirectChannel> observability() {
        return MessageChannels.direct();
    }


}
