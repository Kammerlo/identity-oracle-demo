package org.cardanofoundation.identityapp.controller;

import org.cardanofoundation.identityapp.domain.dto.InteractionData;
import org.cardanofoundation.identityapp.service.IdentityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestParam;


@RequestMapping("/api/v1")
@Slf4j
@RequiredArgsConstructor
@RestController
public class IdentityController {

    private final IdentityService identityService;

    @GetMapping("/interact/{data}")
    public ResponseEntity<InteractionData> interactWithIdentityService(@PathVariable("data") String data) {
        return identityService.interactWithIdentityService(data).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @GetMapping("/oobi")
    public ResponseEntity<String> getOobi() {
        return ResponseEntity.ok(identityService.getOobi());
    }

    @GetMapping("/prefix")
    public ResponseEntity<String> getIdentifierPrefix() {
        return ResponseEntity.ok(identityService.getIdentifierPrefix());
    }

    @PostMapping("/triggerOracle")
    public ResponseEntity getTriggerOracle() {
        identityService.getTriggerOracle();
        return ResponseEntity.ok("Trigger sent");
    }
    
    
    
}
