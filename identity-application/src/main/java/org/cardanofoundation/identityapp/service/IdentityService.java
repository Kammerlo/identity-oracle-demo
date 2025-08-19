package org.cardanofoundation.identityapp.service;

import java.io.IOException;
import java.security.DigestException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.cardanofoundation.identityapp.domain.IdentifierConfig;
import org.cardanofoundation.identityapp.domain.dto.InteractionData;
import org.cardanofoundation.signify.app.aiding.EventResult;
import org.cardanofoundation.signify.app.clienting.SignifyClient;
import org.cardanofoundation.signify.app.coring.Operation;
import org.cardanofoundation.signify.cesr.exceptions.LibsodiumException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdentityService {

    private final SignifyClient client;
    private final IdentifierConfig identifierConfig;
    @Value("${keri.oracleUrl:http://127.0.0.1:9001}")
    private String oracleUrl;

    public Optional<InteractionData> interactWithIdentityService(String data) {
        try {
            EventResult interact =
                    client.identifiers().interact(identifierConfig.getPrefix(), data);
            client.operations().wait(Operation.fromObject(interact.op()));
            Map<String, Object> ked = interact.serder().getKed();
            int interactionIndex = Integer.parseInt(ked.get("s").toString(), 16);
            return Optional.of(InteractionData.builder().identifier(identifierConfig.getPrefix())
                    .sequenceNumber(
                            interactionIndex)
                    .data(data).build());
        } catch (DigestException | LibsodiumException | InterruptedException | IOException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    public String getOobi() {
        try {
            Map<String, Object> stringObjectLinkedHashMap = (Map<String, Object>) client.oobis().get(identifierConfig.getName(), identifierConfig.getRole());
            return ((List<String>) stringObjectLinkedHashMap.get("oobis")).getFirst();
        } catch (LibsodiumException | IOException | InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return null;
    }

    public String getIdentifierPrefix() {
        return identifierConfig.getPrefix();
    }

    // Call the trigger endpoint of the oracle URL with a standard webclient
    public void getTriggerOracle() {
        log.info("Triggering oracle at {}", oracleUrl);
        try {
            String triggerUrl = oracleUrl.endsWith("/") ? oracleUrl + "trigger" : oracleUrl + "/trigger";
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
        } catch (Exception e) {
            // keep behaviour consistent with other methods in this class
            log.error("Error triggering oracle", e);
        }

    }
}
