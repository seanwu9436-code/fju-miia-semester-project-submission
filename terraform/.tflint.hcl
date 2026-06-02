
config {
  module = true
  force  = false
}

plugin "aws" {
  enabled = false
}

plugin "terraform" {
  enabled = true
  preset  = "recommended"
}
