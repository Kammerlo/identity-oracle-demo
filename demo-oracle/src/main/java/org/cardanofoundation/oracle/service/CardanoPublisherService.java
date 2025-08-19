package org.cardanofoundation.oracle.service;

import java.util.List;
import org.cardanofoundation.oracle.domain.IdentityObject;
import org.springframework.stereotype.Service;
import com.bloxbean.cardano.client.account.Account;
import com.bloxbean.cardano.client.address.Address;
import com.bloxbean.cardano.client.api.UtxoSupplier;
import com.bloxbean.cardano.client.api.model.Amount;
import com.bloxbean.cardano.client.api.model.Utxo;
import com.bloxbean.cardano.client.backend.api.BackendService;
import com.bloxbean.cardano.client.backend.api.DefaultUtxoSupplier;
import com.bloxbean.cardano.client.common.model.Network;
import com.bloxbean.cardano.client.function.helper.SignerProviders;
import com.bloxbean.cardano.client.plutus.spec.BytesPlutusData;
import com.bloxbean.cardano.client.plutus.spec.ConstrPlutusData;
import com.bloxbean.cardano.client.plutus.spec.ListPlutusData;
import com.bloxbean.cardano.client.plutus.spec.PlutusData;
import com.bloxbean.cardano.client.plutus.spec.PlutusScript;
import com.bloxbean.cardano.client.quicktx.QuickTxBuilder;
import com.bloxbean.cardano.client.quicktx.ScriptTx;
import com.bloxbean.cardano.client.quicktx.Tx;
import com.bloxbean.cardano.client.quicktx.TxResult;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CardanoPublisherService {

    private final BackendService backendService;
    private final Account account;
    private final Address scriptAddress;
    private final PlutusScript script;
    QuickTxBuilder quickTxBuilder;
    UtxoSupplier utxoSupplier;


    @PostConstruct
    private void init() {
        quickTxBuilder = new QuickTxBuilder(backendService);
        utxoSupplier = new DefaultUtxoSupplier(backendService.getUtxoService());
    }

    public void publishUTxOs(List<IdentityObject> events) {
        // Doing it super simple here for now
        List<Utxo> scriptUtxos = utxoSupplier.getAll(scriptAddress.getAddress());
        if (scriptUtxos.isEmpty()) {
            log.warn("No UTxOs found for script address: {}, topping it up now",
                    scriptAddress.getAddress());
            Tx tx = new Tx().payToAddress(scriptAddress.getAddress(), Amount.ada(100))
                    .withChangeAddress(account.baseAddress()).from(account.baseAddress());
            TxResult result = quickTxBuilder.compose(tx)
                    .withSigner(SignerProviders.signerFrom(account)).completeAndWait();
            if (result.isSuccessful()) {
                log.info("Successfully topped up script address with 100 ADA");
            } else {
                log.error("Failed to top up script address with error: {}", result);
            }
            scriptUtxos = utxoSupplier.getAll(scriptAddress.getAddress());
        }

        ScriptTx scriptTx = new ScriptTx().collectFrom(scriptUtxos, PlutusData.unit())
                .attachSpendingValidator(script)
                .withChangeAddress(scriptAddress.getAddress());
        for (IdentityObject identityObject : events) {
            ConstrPlutusData data = ConstrPlutusData.builder().alternative(0)
                    .data(ListPlutusData.of(BytesPlutusData.of(identityObject.getIdentifier()),
                            BytesPlutusData.of(identityObject.getSequenceNumber()),
                            BytesPlutusData.of(identityObject.getData())))
                    .build();
            scriptTx.payToContract(scriptAddress.getAddress(), Amount.ada(2), data);
            log.info("Adding IdentityObject to script transaction: {}", identityObject);
        }
        
        TxResult result = quickTxBuilder.compose(scriptTx)
                .feePayer(account.baseAddress())
                .withSigner(SignerProviders.signerFrom(account))
                .mergeOutputs(false)
                .completeAndWait();
        scriptUtxos = utxoSupplier.getAll(scriptAddress.getAddress());
        log.info("Published UTxOs result is: {}", result);
    }
}
