package org.cardanofoundation.oracle.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.cardanofoundation.oracle.service.OracleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RequestMapping("/api/v1")
@Slf4j
@RequiredArgsConstructor
@RestController
public class OracleController {

    private final OracleService oracleService;

    @GetMapping("/trigger")
    public ResponseEntity<String> trigger() {
        return ResponseEntity.ok(oracleService.trigger());
    }
    
    

}
