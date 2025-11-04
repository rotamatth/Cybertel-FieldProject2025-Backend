Cybertel FieldProject 2025 - Backend

This repository contains the backend service for the Cybertel FieldProject 2025, an IoT-based smart agriculture platform.
It provides APIs for managing farms, sensors, and real-time measurements, with secure authentication through Keycloak and live data ingestion via MQTT.

⸻

Tech Stack

• Java 21
• Spring Boot 3
• Spring Web, Spring Data JPA, Spring Security (OAuth2 Resource Server)
• MySQL
• Keycloak for authentication and JWT authorization
• MQTT (via Eclipse Paho)
• Gradle 8.14 for build automation

⸻

Architecture Overview

The backend follows a layered architecture that promotes separation of concerns:

controllers/      → REST endpoints  
services/         → business logic, validation, and event handling  
repositories/     → Spring Data JPA repositories  
entities/         → JPA domain models  
DTOs/             → input/output data transfer objects  
mqtt_connection/  → MQTT listener and message processing  
configuration/    → security and application configuration

Core Domain Model

• User — authenticated via Keycloak ("sub" claim)
• Farm — represents a managed agricultural area
• Sensor — device linked to a farm that produces measurements
• Measure — individual data entries collected from sensors
• Notification — created when danger thresholds are exceeded

⸻

Prerequisites

Before running, ensure the following is installed and configured:

• Java 21 or newer
• Gradle 8 or newer
• MySQL (local or remote instance)
• Keycloak instance configured with:
• realm (for example, cybertel-stage)
• client (public or confidential)
• correct redirect URIs and roles

Optional:
• MQTT broker (for example, Mosquitto) for live data simulation

⸻

Running Locally

->Clone the Repository

git clone https://gitlab.com/cybertel-group/fieldproject-2025/backend.git
cd backend

->Configure Environment Variables

Define these environment variables in your IntelliJ run configuration or shell:

DB_HOST=192.168.10.4
DB_NAME=fiel_project_2025
DB_PORT=3306
DB_USER= //TODO 
DB_PWD= //TODO
IP=localhost
ISSUER_URI=http://192.168.10.4:8080/realms/cybertel-stage
JWK_SET_URI=http://192.168.10.4:8080/realms/cybertel-stage/protocol/openid-connect/certs
RESOURCE_ID=backend-application
SERVER_PORT=3000

Alternatively, these can be defined in application.yml.

⸻

->Build and Run

Using Gradle:

./gradlew clean build
./gradlew bootRun

The application will start on:

http://localhost:3000

⸻

Security

• The application acts as an OAuth2 resource server.
• Authentication and authorization are managed through Keycloak.
• Tokens are validated automatically using the issuer URL.
• The authenticated user is injected into controller methods as a Jwt principal.

⸻

MQTT Integration

The MQTT subscriber (MqttSubscriber.java) listens for messages on the configured topic and:
• Parses payloads into MeasureDTO objects.
• Stores data in the database.
• Publishes DangerNotificationEvent if unsafe conditions are detected.

This enables real-time alerting through the notification system.

⸻

Project Structure

backend/
├── src/
│   ├── main/java/cybertel/fieldproject/backend/
│   │   ├── configuration/
│   │   ├── controllers/
│   │   ├── DTOs/
│   │   ├── entities/
│   │   ├── events/
│   │   ├── mqtt_connection/
│   │   ├── repositories/
│   │   └── services/
│   └── resources/
│       └── application.yml
├── build.gradle
└── settings.gradle


⸻

Developer Notes

• Database access is managed through Spring Data JPA.
• Entities use UUIDs for identifiers.
• Services enforce ownership and validation per user.
• Notifications are event-driven using Spring’s ApplicationEventPublisher.

⸻

License

© 2025 Cybertel Group — All rights reserved.
Internal academic and research use only.

⸻
