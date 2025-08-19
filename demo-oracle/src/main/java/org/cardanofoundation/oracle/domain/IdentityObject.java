package org.cardanofoundation.oracle.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class IdentityObject {
    private String identifier;
    private String sequenceNumber;
    private String data;
}
