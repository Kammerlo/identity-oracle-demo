package org.cardanofoundation.identityapp.config;

import org.cardanofoundation.identityapp.domain.IdentifierConfig;
import org.cardanofoundation.signify.app.aiding.CreateIdentifierArgs;
import org.cardanofoundation.signify.app.aiding.EventResult;
import org.cardanofoundation.signify.app.clienting.SignifyClient;
import org.cardanofoundation.signify.app.coring.Operation;
import org.cardanofoundation.signify.cesr.Salter;
import org.cardanofoundation.signify.core.States;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SignifyClientConfig {

    @Bean
    public SignifyClient signifyClient(@Value("${keri.url}") String url,
            @Value("${keri.identifier.bran}") String bran, @Value("${keri.bootUrl}") String bootUrl)
            throws Exception {
        SignifyClient client = new SignifyClient(url, bran, Salter.Tier.low, bootUrl, null);
        try {
            client.connect();
        } catch (Exception e) {
            client.boot();
            client.connect();
        }
        return client;
    }

    @Bean
    public IdentifierConfig createIdentifier(
            @Value("${keri.identifier.identifierName}") String identifierName,
            @Value("${keri.identifier.role}") String role, SignifyClient client) throws Exception {
        String prefix;
        try {
            States.HabState habState = client.identifiers().get(identifierName);
            prefix = habState.getPrefix();
        } catch (Exception e) {
            EventResult eventResult = client.identifiers().create(identifierName, CreateIdentifierArgs.builder()
                    .build());
            client.operations().wait(Operation.fromObject(eventResult.op()));
            prefix = eventResult.serder().getPre();
            client.identifiers().addEndRole(identifierName, role, client.getAgent().getPre(), null);
        }
        return IdentifierConfig.builder()
                .prefix(prefix)
                .name(identifierName)
                .role(role)
                .build();
    }

}
