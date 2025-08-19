package org.cardanofoundation.oracle.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.bloxbean.cardano.client.account.Account;
import com.bloxbean.cardano.client.address.Address;
import com.bloxbean.cardano.client.address.AddressProvider;
import com.bloxbean.cardano.client.backend.api.BackendService;
import com.bloxbean.cardano.client.backend.blockfrost.service.BFBackendService;
import com.bloxbean.cardano.client.common.model.Network;
import com.bloxbean.cardano.client.common.model.Networks;
import com.bloxbean.cardano.client.plutus.blueprint.PlutusBlueprintUtil;
import com.bloxbean.cardano.client.plutus.blueprint.model.PlutusVersion;
import com.bloxbean.cardano.client.plutus.spec.PlutusScript;
import com.bloxbean.cardano.client.plutus.spec.PlutusV3Script;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class CardanoConfig {
    

    @Bean
    public BackendService backendService(@Value("${cardano.blockfrost.url}") String backendUrl, @Value("${cardano.blockfrost.key}") String backendKey) {
        return new BFBackendService(backendUrl, backendKey);
    }

    @Bean
    public Network getNetwork() {
        return Networks.testnet(); // Hardcoded to use yaci-devkit
    }

    @Bean
    public Account getAccount(@Value("${cardano.mnemonic}") String mnemonic, Network network) {
        return Account.createFromMnemonic(network, mnemonic);
    }

    @Bean
    public Address getScriptAddress(Network network, PlutusScript script) {
       
        return AddressProvider.getEntAddress(script, network);
    }

    @Bean
    public PlutusScript getScript() {
        return PlutusV3Script.builder()
            .type("PlutusScriptV3")
            .cborHex("46450101002499") // Always True script
            .build();
    }

}
