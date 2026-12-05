output "public_ip" {
  description = "The server's public IP address."
  value       = oci_core_instance.api.public_ip
}

output "next_step_dns" {
  description = "Create this DNS record at your domain's DNS provider."
  value       = "A record: ${var.api_domain} -> ${oci_core_instance.api.public_ip}"
}

output "ssh" {
  description = "Log in to the server."
  value       = "ssh ubuntu@${oci_core_instance.api.public_ip}"
}

output "watch_progress" {
  description = "Follow the first-boot setup (about 15-25 minutes, then it waits for DNS)."
  value       = "ssh ubuntu@${oci_core_instance.api.public_ip} sudo tail -f /var/log/careerforge-bootstrap.log"
}

output "health_url" {
  description = "Shows {\"status\":\"UP\"} once the API is running."
  value       = "https://${var.api_domain}/actuator/health"
}
