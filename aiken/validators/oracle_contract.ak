use aiken/crypto.{VerificationKeyHash}
use cardano/transaction.{OutputReference, Transaction}
use cocktail/vodka_extra_signatories.{key_signed}

validator oracle_contract(owner: VerificationKeyHash) {
  spend(
    _datum: Option<Data>,
    _redeemer: Data,
    _utxo: OutputReference,
    self: Transaction,
  ) {
    // we are keeping it simple and not adding any logic here. The owner can spend the funds.
    let Transaction { extra_signatories, .. } = self
    key_signed(extra_signatories, owner)
  }

  else(_) {
    fail
  }
}
