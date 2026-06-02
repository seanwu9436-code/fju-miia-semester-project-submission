
locals {
  state = {
    vault_cred = data.terraform_remote_state.bootstrap_creds.outputs
  }
}