"""Generates the synthetic résumé used by the e2e smoke test (no real personal data). Requires python-docx."""
import sys
from docx import Document

TEXT = """PRIYA SHARMA
Senior Backend Engineer
priya.sharma@example.test | +91 98765 43210 | Bengaluru, India
linkedin.com/in/priya-sharma-test | github.com/priyatest

SUMMARY
Backend engineer with 7 years of experience building payment and payroll platforms in Java.

EXPERIENCE
Senior Software Engineer | Finly Payments | Bengaluru, India
Jan 2021 – Present
• Designed an event-driven settlement service on Kafka and Spring Boot handling 2M events/day.
• Reduced p95 API latency from 800ms to 200ms by introducing Redis caching.
• Mentored 4 engineers and led design reviews for the payments team.
Software Engineer — Ledgerly
Jul 2018 - Dec 2020
• Built REST APIs in Java 11 with PostgreSQL for invoicing, used by 300 business customers across India.
• Migrated deployments to Docker and Kubernetes.

EDUCATION
B.Tech in Computer Science, National Institute of Technology Trichy, 2014 – 2018

SKILLS
Languages: Java, Python, SQL, Go
Frameworks: Spring Boot, Hibernate
Cloud & DevOps: AWS, Docker, Kubernetes, Terraform

CERTIFICATIONS
AWS Certified Solutions Architect – Associate, Amazon Web Services, 2022

PROJECTS
Open Ledger | github.com/priyatest/open-ledger
• Double-entry bookkeeping library in Kotlin with 1,200 GitHub stars."""

doc = Document()
for line in TEXT.split("\n"):
    doc.add_paragraph(line)
doc.save(sys.argv[1] if len(sys.argv) > 1 else "priya-sharma.docx")
