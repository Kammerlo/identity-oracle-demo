package org.cardanofoundation.oracle.config;

import org.cardanofoundation.signify.app.clienting.SignifyClient;
import org.cardanofoundation.signify.app.coring.Coring;
import org.cardanofoundation.signify.cesr.Salter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class SignifyClientConfig {

    @Bean
    public SignifyClient signifyClient(@Value("${keri.url}") String url,
            @Value("${keri.bootUrl}") String bootUrl) throws Exception {
        log.info("Creating SignifyClient with URL: {}, Boot URL: {}", url, bootUrl);
        String bran = Coring.randomPasscode();
        SignifyClient client = new SignifyClient(url, bran, Salter.Tier.low, bootUrl, null);
        try {
            client.connect();
        } catch (Exception e) {
            client.boot();
            client.connect();
        }
        return client;
    }
}
