package org.cardanofoundation.identityapp.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Builder
@Getter
@Setter
public class InteractionData {
    
    private String identifier;
    private Integer sequenceNumber;
    private String data;
}
