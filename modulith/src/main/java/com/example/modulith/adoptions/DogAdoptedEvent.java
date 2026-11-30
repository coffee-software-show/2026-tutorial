package com.example.modulith.adoptions;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.dsl.DirectChannelSpec;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageChannels;
import org.springframework.integration.file.dsl.FileWritingMessageHandlerSpec;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.file.outbound.FileWritingMessageHandler;
import org.springframework.integration.json.ObjectToJsonTransformer;
import org.springframework.messaging.MessageChannel;
import org.springframework.modulith.events.Externalized;

import java.io.File;

@Externalized(ModulithEventExternalizationIntegrationFlow.FILES_OUTBOUND_INTEGRATION_FLOW_MESSAGE_CHANNEL)
public record DogAdoptedEvent(int dogId) {
}

@Configuration
class ModulithEventExternalizationIntegrationFlow {


    static final String FILES_OUTBOUND_INTEGRATION_FLOW_MESSAGE_CHANNEL = "filesOutboundIntegrationFlow";

    @Bean(FILES_OUTBOUND_INTEGRATION_FLOW_MESSAGE_CHANNEL)
    DirectChannelSpec filesOutboundIntegrationFlow() {
        return MessageChannels.direct();
    }

    @Bean
    FileWritingMessageHandlerSpec fileWritingMessageHandler(@Value("file://${HOME}/Desktop/adoptions") File out) {
        return Files
                .outboundAdapter(out) //
                .autoCreateDirectory(true); //
    }

    @Bean
    IntegrationFlow eventExternalizationIntegrationFlow(
            @Qualifier(FILES_OUTBOUND_INTEGRATION_FLOW_MESSAGE_CHANNEL) MessageChannel channel,
            FileWritingMessageHandler fileWritingMessageHandler) {
        return IntegrationFlow
                .from(channel)
                .handle((GenericHandler<DogAdoptedEvent>) (payload, headers) -> {
                    IO.println("DogAdoptedEvent received: " + payload + " " + headers);
                    return payload;
                })
                .transform(new ObjectToJsonTransformer())
                .handle(fileWritingMessageHandler)
                .get();
    }
}