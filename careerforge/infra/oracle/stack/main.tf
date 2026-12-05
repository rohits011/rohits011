# CareerForge API server on Oracle Cloud (Plan A), for OCI Resource Manager.
#
# Creates a VCN with a public subnet (ports 22, 80 and 443 open), and one Ampere A1 Ubuntu 24.04 instance. On first boot
# the instance clones the repository and runs infra/oracle/bootstrap.sh, which installs Docker, builds the API image
# on the server, generates secrets locally, waits for DNS, obtains a Let's Encrypt certificate and starts the stack.
# See docs/deploy.md, "Automated setup on Oracle Cloud".

terraform {
  required_version = ">= 1.2.0"
  required_providers {
    oci = {
      source  = "oracle/oci"
      version = ">= 5.0.0"
    }
  }
}

provider "oci" {
  region = var.region
}

locals {
  name        = "careerforge"
  web_origins = var.web_origins != "" ? var.web_origins : "https://${var.firebase_project_id}.web.app,https://${var.firebase_project_id}.firebaseapp.com"
  ad          = var.availability_domain != "" ? var.availability_domain : data.oci_identity_availability_domains.ads.availability_domains[0].name
  vcn_cidr    = "10.0.0.0/16"
  subnet_cidr = "10.0.0.0/24"
}

data "oci_identity_availability_domains" "ads" {
  compartment_id = var.tenancy_ocid
}

# Newest Canonical Ubuntu 24.04 (not Minimal) image that supports the A1 shape, i.e. aarch64.
data "oci_core_images" "ubuntu" {
  compartment_id           = var.compartment_ocid
  operating_system         = "Canonical Ubuntu"
  operating_system_version = "24.04"
  shape                    = "VM.Standard.A1.Flex"
  sort_by                  = "TIMECREATED"
  sort_order               = "DESC"
}

# ---------------------------------------------------------------- network
resource "oci_core_vcn" "main" {
  compartment_id = var.compartment_ocid
  cidr_blocks    = [local.vcn_cidr]
  display_name   = "${local.name}-vcn"
  dns_label      = local.name
}

resource "oci_core_internet_gateway" "main" {
  compartment_id = var.compartment_ocid
  vcn_id         = oci_core_vcn.main.id
  display_name   = "${local.name}-igw"
  enabled        = true
}

resource "oci_core_route_table" "public" {
  compartment_id = var.compartment_ocid
  vcn_id         = oci_core_vcn.main.id
  display_name   = "${local.name}-public-rt"
  route_rules {
    destination       = "0.0.0.0/0"
    destination_type  = "CIDR_BLOCK"
    network_entity_id = oci_core_internet_gateway.main.id
  }
}

resource "oci_core_security_list" "public" {
  compartment_id = var.compartment_ocid
  vcn_id         = oci_core_vcn.main.id
  display_name   = "${local.name}-public-sl"

  egress_security_rules {
    destination = "0.0.0.0/0"
    protocol    = "all"
  }

  ingress_security_rules {
    description = "SSH"
    protocol    = "6"
    source      = var.ssh_source_cidr
    tcp_options {
      min = 22
      max = 22
    }
  }

  ingress_security_rules {
    description = "HTTP (Let's Encrypt challenge and redirect to HTTPS)"
    protocol    = "6"
    source      = "0.0.0.0/0"
    tcp_options {
      min = 80
      max = 80
    }
  }

  ingress_security_rules {
    description = "HTTPS (API)"
    protocol    = "6"
    source      = "0.0.0.0/0"
    tcp_options {
      min = 443
      max = 443
    }
  }

  ingress_security_rules {
    description = "Path MTU discovery"
    protocol    = "1"
    source      = "0.0.0.0/0"
    icmp_options {
      type = 3
      code = 4
    }
  }

  ingress_security_rules {
    description = "ICMP destination unreachable within the VCN"
    protocol    = "1"
    source      = local.vcn_cidr
    icmp_options {
      type = 3
    }
  }
}

resource "oci_core_subnet" "public" {
  compartment_id             = var.compartment_ocid
  vcn_id                     = oci_core_vcn.main.id
  cidr_block                 = local.subnet_cidr
  display_name               = "${local.name}-public"
  dns_label                  = "public"
  route_table_id             = oci_core_route_table.public.id
  security_list_ids          = [oci_core_security_list.public.id]
  prohibit_public_ip_on_vnic = false
}

# ---------------------------------------------------------------- server
resource "oci_core_instance" "api" {
  availability_domain = local.ad
  compartment_id      = var.compartment_ocid
  display_name        = "${local.name}-api"
  shape               = "VM.Standard.A1.Flex"

  shape_config {
    ocpus         = var.ocpus
    memory_in_gbs = var.memory_in_gbs
  }

  source_details {
    source_type             = "image"
    source_id               = data.oci_core_images.ubuntu.images[0].id
    boot_volume_size_in_gbs = var.boot_volume_gbs
  }

  create_vnic_details {
    subnet_id        = oci_core_subnet.public.id
    assign_public_ip = true
    hostname_label   = "api"
  }

  metadata = {
    ssh_authorized_keys = trimspace(var.ssh_public_key)
    user_data = base64encode(templatefile("${path.module}/cloud-init.sh.tftpl", {
      repo_url            = var.repo_url
      git_ref             = var.git_ref
      api_domain          = var.api_domain
      letsencrypt_email   = var.letsencrypt_email
      firebase_project_id = var.firebase_project_id
      web_origins         = local.web_origins
    }))
  }

  # The database lives on the boot volume. Keep it if the instance is ever terminated, and never replace the instance
  # just because a newer Ubuntu image appeared or a setting changed (re-run bootstrap.sh on the server instead).
  preserve_boot_volume = true
  lifecycle {
    ignore_changes = [metadata, source_details[0].source_id, defined_tags]
  }
}
