package org.cardanofoundation.oracle.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.cardanofoundation.oracle.domain.IdentityObject;
import org.cardanofoundation.signify.app.clienting.SignifyClient;
import org.cardanofoundation.signify.app.coring.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OracleService {

    private final SignifyClient client;
    private final CardanoPublisherService cardanoPublisherService;
    @Value("${keri.appUrl}")
    private String appUrl;
    private String prefix;

    private int interactionIndexChecked = 0;

    public String resolveOobis() throws Exception {
        prefix = getDataFromApp("prefix");
        String oobi = getDataFromApp("oobi");
        Object resolve = client.oobis().resolve(oobi, null);
        Operation operation = Operation.fromObject(resolve);
        client.operations().wait(operation);
        return "Done";
    }

    private String getDataFromApp(String endpoint) {
        try {
            String triggerUrl = appUrl.endsWith("/") ? appUrl + endpoint : appUrl + "/" + endpoint;
            HttpClient http = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(triggerUrl))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                log.info("Trigger request to {} returned status {}, body: {}", triggerUrl, status, response.body());
            }
            return response.body();
        } catch (Exception e) {
            // keep behaviour consistent with other methods in this class
            log.error("Error triggering oracle", e);
        }
        return null;
    }

    public String trigger() {
        try {
            resolveOobis();
            List<Object> keyEventLog = (List<Object>) client.keyEvents().get(prefix);
            List<IdentityObject> kelEvents = new ArrayList<>();
            while(keyEventLog.size() > interactionIndexChecked) {
                Map<String, Object> interactionEvent = (Map<String, Object>) keyEventLog.get(interactionIndexChecked);
                Map<String, Object> verifiedKed = (Map<String, Object>) interactionEvent.get("ked");
                List<String> messages = (List<String>) verifiedKed.get("a");
                messages.stream().forEach(m -> log.info("Index: {} Message: {}", m, interactionIndexChecked));
                messages.stream().map(m -> IdentityObject.builder()
                        .identifier(prefix)
                        .sequenceNumber(Integer.toHexString(interactionIndexChecked))
                        .data(m)
                        .build())
                        .forEach(kelEvents::add);
                // Process the event
                interactionIndexChecked++;
            }
            if(kelEvents.size() > 0) {
                log.info("Processed {} events, publishing now", kelEvents.size());
                cardanoPublisherService.publishUTxOs(kelEvents);
            } else {
                log.info("No new events to process");
            }
        } catch (Exception e) {
            log.error("Error triggering oracle", e);
        }
        return null;
    }
    
}
