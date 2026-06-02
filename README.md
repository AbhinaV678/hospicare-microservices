# 🏥 Hospicare Platform Core Architecture

Hospicare is an enterprise-grade backend infrastructure designed for secure, distributed healthcare management. This repository contains the core microservices, event-driven integrations, and AWS Cloud Development Kit (CDK) deployment scripts required to locally emulate and run the platform.

---

## 🏗️ System Architecture

The platform utilizes a distributed microservices pattern to ensure independent scaling, fault isolation, and optimized inter-service communication.

Architecture diagram ( created with Mermaid ) :
<img width="5926" height="4377" alt="Patient Service Task-2026-06-02-164515" src="https://github.com/user-attachments/assets/1a4e1a4e-62bf-48d9-a605-14a83c4eaf85" />


## 💻 Tech Stack & Infrastructure

* **Backend Framework:** `Java 21` | `Spring Boot 3.4`
* **Databases:** `PostgreSQL 16` *(Amazon RDS Emulation)*
* **API Gateway:** `Spring Cloud Gateway`
* **Synchronous Communication:** `gRPC` & `Protocol Buffers (Protobuf)`
* **Asynchronous Messaging:** `Apache Kafka` *(Amazon MSK Emulation)*
* **Infrastructure as Code (IaC):** `AWS CDK for Java`
* **Containerization & Deployment:** `Docker` | `MiniStack` *(Local AWS Emulation)*
* **API Documentation:** `OpenAPI 3.0` | `Swagger UI`

---

## 🧠 Architecture Decisions & Engineering Challenges

### 1. Hybrid Communication Protocols (gRPC + Kafka)
To optimize internal network traffic, the architecture moves away from standard REST-to-REST internal calls:

* ⚡ **gRPC (Synchronous):** Used between the `Patient Service` and `Billing Service`. Because financial verification requires immediate consistency, gRPC was chosen for its low latency and compressed binary payloads.
* 📨 **Apache Kafka (Asynchronous):** Used to decouple the `Analytics Service`. When a patient record is created, the `Patient Service` fires a "fire-and-forget" event to the `patient` topic, allowing the Analytics engine to consume data at its own pace without blocking the main thread.

### 2. Infrastructure as Code (IaC) via AWS CDK
The entire environment (VPC, ECS Clusters, Fargate Tasks, and RDS instances) is defined programmatically using **AWS CDK** in `Ministack.java`. This ensures deployments are highly repeatable and completely eliminates the need for manual console configuration.

### 3. Container Network Resolution & API Gateway Routing
During the transition to local AWS emulation via MiniStack, the API Gateway initially struggled to proxy requests to the backend microservices. Early iterations relied on host-bound networking, which caused traffic to unnecessarily exit the container network and hit the host machine.

> **✅ The Solution:** The routing architecture was refactored to utilize native Docker bridge DNS resolution. By updating the API Gateway's configuration to target service names directly, the gateway now successfully proxies requests entirely within the isolated network. This accurately mirrors how AWS Cloud Map resolves internal DNS for ECS Fargate tasks in a production VPC.

```properties
# Native container DNS routing in API Gateway
spring.cloud.gateway.routes[1].id=patient-service-route
spring.cloud.gateway.routes[1].uri=http://patient-service:4000
spring.cloud.gateway.routes[1].predicates[0]=Path=/api/patients/**

Similarly, inter-service environment variables in the CDK stack were updated to rely on container networking rather than host bindings:

// Ministack.java - ECS Task Definition Configuration
Map.of(
    "BILLING_SERVICE_ADDRESS", "billing-service",
    "BILLING_SERVICE_GRPC_PORT", "9001"
)
```

## 📸 Deployment & Testing Gallery

*(Proof of successful local deployment, container orchestration, and API routing).*

### Infrastructure Deployment via CDK
Deploying the VPC, databases, and container tasks natively from the terminal via MiniStack.

<img width="1919" height="1025" alt="Deployment_success" src="https://github.com/user-attachments/assets/22d1a1b4-656d-4867-b66f-c46748307433" />


### Docker Container Orchestration
Verification of all active microservices running locally via Docker, emulating the production Fargate task configurations on their designated ports.

<img width="1919" height="916" alt="docker2" src="https://github.com/user-attachments/assets/f63e66c4-b6bb-404c-af1b-0c56975e9042" />

<img width="1919" height="1018" alt="Docker" src="https://github.com/user-attachments/assets/8ca9d60c-3e35-430c-91d7-7c1b4d235609" />



### End-to-End API Validation (Postman)
Successfully retrieving data routed through the API Gateway, verified via JWT filters, and resolving internal gRPC dependencies.

Retrieving token for authentication during login :
<img width="1919" height="1020" alt="RetriveToken" src="https://github.com/user-attachments/assets/8083be51-0391-4c5a-9da8-89e50032944a" />

Validating the token :
<img width="1919" height="1022" alt="ValidateToken" src="https://github.com/user-attachments/assets/661ef315-fcd9-412b-95d2-764171620373" />

Getting the list of patients :
<img width="1919" height="1023" alt="getpatients" src="https://github.com/user-attachments/assets/92382e82-60aa-406a-8ace-84955ab6545e" />

Creating a patient :
<img width="1919" height="1025" alt="CreatePatients" src="https://github.com/user-attachments/assets/586d5247-4e3f-4835-86b4-933e6dbacad4" />

Updating a existing patient :
<img width="1917" height="1012" alt="UpdatePatients" src="https://github.com/user-attachments/assets/18655ad7-e353-4ca0-88ec-aa0aa1acddeb" />

Deleting a patient :
<img width="1919" height="1022" alt="deletePatient" src="https://github.com/user-attachments/assets/e8121eb0-0340-4768-ba9e-0bbec953584c" />

Dummy user for authentication :
<img width="1919" height="1017" alt="authdbcredentails" src="https://github.com/user-attachments/assets/9ea2382e-b1d2-4c2f-8be6-359dbbe7eb19" />

List of updated patients :
<img width="1919" height="1025" alt="patientsDb" src="https://github.com/user-attachments/assets/e00b688f-1a04-4aae-af23-7b07e876eb4e" />

gRPC request for creating a mock billing account :
<img width="1919" height="1022" alt="grpc" src="https://github.com/user-attachments/assets/8d5110fb-e8ed-47fd-be57-d8e5fa5cfa21" />

## 📖 API Documentation (Swagger UI)

The platform utilizes **OpenAPI/Swagger** for live, interactive API documentation. You can explore the endpoint schemas, payload requirements, and test requests directly through your browser.

Once the infrastructure is deployed, the API Gateway dynamically routes the documentation schemas via the custom local domain:

* **Patient Service JSON Specs:** `http://api.patient-management.cloud.localtest.me:4004/api-docs/patients`
* **Auth Service JSON Specs:** `http://api.patient-management.cloud.localtest.me:4004/api-docs/auth`










