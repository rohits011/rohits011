# Filled in automatically by OCI Resource Manager.
variable "tenancy_ocid" { type = string }
variable "region" { type = string }
variable "compartment_ocid" {
  type        = string
  description = "Compartment for the network and the server."
}

# ---- server
variable "availability_domain" {
  type        = string
  default     = ""
  description = "Availability domain name. Empty = the first one in the region."
}

variable "ocpus" {
  type        = number
  default     = 1
  description = "Ampere A1 OCPUs (Always Free allows a small total across all A1 instances)."
  validation {
    condition     = var.ocpus >= 1 && var.ocpus <= 4 && floor(var.ocpus) == var.ocpus
    error_message = "ocpus must be a whole number from 1 to 4."
  }
}

variable "memory_in_gbs" {
  type        = number
  default     = 6
  description = "Memory in GB. 6 GB is enough for the API, PostgreSQL and nginx, and for building the image on the server."
  validation {
    condition     = var.memory_in_gbs >= 4 && var.memory_in_gbs <= 24
    error_message = "memory_in_gbs must be between 4 and 24."
  }
}

variable "boot_volume_gbs" {
  type        = number
  default     = 50
  description = "Boot volume size in GB (holds the OS, Docker images and the database)."
  validation {
    condition     = var.boot_volume_gbs >= 50 && var.boot_volume_gbs <= 200
    error_message = "boot_volume_gbs must be between 50 and 200."
  }
}

variable "ssh_public_key" {
  type        = string
  description = "Your SSH public key (one line, e.g. ssh-ed25519 AAAA... you@laptop). Log in as user 'ubuntu'."
  validation {
    condition     = can(regex("^(ssh-(ed25519|rsa)|ecdsa-sha2-nistp(256|384|521)) [A-Za-z0-9+/=]+( .*)?$", trimspace(var.ssh_public_key)))
    error_message = "ssh_public_key must be a single OpenSSH public key line."
  }
}

variable "ssh_source_cidr" {
  type        = string
  default     = "0.0.0.0/0"
  description = "Addresses allowed to reach SSH (port 22). Narrow this to your own IP (x.x.x.x/32) if it is fixed."
  validation {
    condition     = can(cidrhost(var.ssh_source_cidr, 0))
    error_message = "ssh_source_cidr must be a CIDR block such as 203.0.113.7/32."
  }
}

# ---- application
variable "api_domain" {
  type        = string
  description = "Host name for the API, e.g. api.example.com. After Apply, create a DNS A record for it pointing at the server's IP."
  validation {
    condition     = can(regex("^([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}$", var.api_domain))
    error_message = "api_domain must be a lower-case host name such as api.example.com."
  }
}

variable "letsencrypt_email" {
  type        = string
  description = "E-mail address for Let's Encrypt certificate notices."
  validation {
    condition     = can(regex("^[^@\\s'\"$`\\\\]+@[^@\\s'\"$`\\\\]+\\.[a-z]{2,}$", var.letsencrypt_email))
    error_message = "letsencrypt_email must be an e-mail address."
  }
}

variable "firebase_project_id" {
  type        = string
  description = "Firebase project ID (Project settings > General). The API accepts sign-in tokens from this project only."
  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{4,28}[a-z0-9]$", var.firebase_project_id))
    error_message = "firebase_project_id must be a Firebase project ID such as careerforge-12345."
  }
}

variable "web_origins" {
  type        = string
  default     = ""
  description = "Comma-separated origins the web app is served from. Empty = https://<project>.web.app and https://<project>.firebaseapp.com."
  validation {
    condition     = var.web_origins == "" || can(regex("^https://[a-z0-9.-]+(:[0-9]+)?(,https://[a-z0-9.-]+(:[0-9]+)?)*$", var.web_origins))
    error_message = "web_origins must be comma-separated https origins without paths, e.g. https://app.example.com."
  }
}

variable "repo_url" {
  type        = string
  default     = "https://github.com/rohits011/rohits011.git"
  description = "Public Git repository the server builds CareerForge from."
  validation {
    condition     = can(regex("^https://[A-Za-z0-9./_-]+$", var.repo_url))
    error_message = "repo_url must be an https Git URL."
  }
}

variable "git_ref" {
  type        = string
  default     = "claude/exciting-rubin-n0cbc2"
  description = "Branch or tag to deploy."
  validation {
    condition     = can(regex("^[A-Za-z0-9._/-]+$", var.git_ref))
    error_message = "git_ref must be a branch or tag name."
  }
}
