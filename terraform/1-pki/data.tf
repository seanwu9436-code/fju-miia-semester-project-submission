
data "terraform_remote_state" "bootstrap_creds" {
  backend = "local"
  config = {
    path = "${path.root}/../0-bootstrap/terraform.tfstate"
  }
}