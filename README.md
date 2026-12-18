# DataGateway

The service is built with Java using Spring Boot and Gradle for building and dependency management.
Please visit [Data Gateway portfolio page](https://levantine.io/documents/portfolio/datagateway.html) for more information.

## Features

- **Infrastructure as Code**: Managed with Terraform to ensure consistency and reproducibility across environments.
- **Continuous Integration and Deployment**: Automated with GitHub Actions to run Terraform state, compile and build docker images, upload to ECR and deploy images into a Kubernetes cluster.
- **Spring Boot Application**: Leverages Spring Boot because it's popular and something that's not another Flask app.
## Authentication

Clients send an API token in the `Authorization` header (`/amIAGoodMouse`, `/analytics`).

- **Tokens are random:** 256 bits from `SecureRandom`. Only their SHA-256 is stored, in a unique column, so the database never holds a usable token.
- **Issuing tokens needs an admin secret:** `POST /generateToken` (body `{"email": "<who it's for>"}`) and `GET /listTokens` require the `X-Admin-Token` header to match the `DATAGATEWAY_ADMIN_TOKEN` environment variable. If that variable isn't set, both endpoints refuse every request. `/listTokens` returns ids, labels and dates, never hashes.
- **Deployment:** the Ansible deploy creates the admin secret in Vault, sets it on the pod, and issues thisper's token when it's missing or no longer valid.
