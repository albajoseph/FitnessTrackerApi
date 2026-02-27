# Fitness Tracker API

A comprehensive RESTful API built with **Spring Boot** to manage fitness data from various client applications. This project implements advanced backend features including custom security filters, API key management, and automated rate limiting using the Token Bucket algorithm.



## 🛠 Tech Stack
* **Language:** Java 17
* **Framework:** Spring Boot 3.x
* **Security:** Spring Security (Basic Auth + Custom API Key Filter)
* **Persistence:** Spring Data JPA with H2 Database
* **Validation:** Jakarta Bean Validation (Hibernate Validator)
* **Build Tool:** Gradle

---

## 🚀 Features

### 1. Developer Management
Developers can register accounts to gain access to the platform ecosystem.
* **Signup:** Open registration for new developers.
* **Authentication:** Secured via **Basic HTTP Authentication**.
* **Authorization:** Strict ID-matching; developers can only access their own profile and their own registered applications.

### 2. Application Registration
Authenticated developers can register applications (Web, Mobile, etc.) to get a unique **API Key**.
* **Categories:** * `basic`: Subject to rate limits.
    * `premium`: Unlimited access.
* **API Key Generation:** Secure 160-bit hex-encoded keys generated via `SecureRandom`.

### 3. Fitness Tracking
Client applications use their API keys to upload and retrieve fitness data.
* **X-API-Key Header:** Custom authentication mechanism for tracker endpoints.
* **Publisher Tracking:** Every fitness record automatically logs the name of the application that uploaded it.

### 4. Rate Limiting
To ensure fair use and server stability, a **Token Bucket** algorithm is implemented.
* **Limit:** `basic` applications are limited to **1 request per second**.
* **Enforcement:** A custom `OncePerRequestFilter` intercepts requests and returns `429 Too Many Requests` if the limit is exceeded.



---

## 📖 API Reference

### Developers
| Method | Endpoint | Description | Auth |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/developers/signup` | Create developer account | None |
| `GET` | `/api/developers/{id}` | Get profile & registered apps | Basic Auth |

### Applications
| Method | Endpoint | Description | Auth |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/applications/register` | Register an app & get API Key | Basic Auth |

### Fitness Tracker
| Method | Endpoint | Description | Auth |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/tracker` | Upload fitness record | X-API-Key |
| `GET` | `/api/tracker` | List all records (Newest first) | X-API-Key |

---

## 🚦 Getting Started

### Prerequisites
* JDK 17
* Gradle (wrapper included)

### Configuration
The project uses a file-based H2 database. Ensure your `src/resources/application.properties` includes:
```properties
spring.datasource.url=jdbc:h2:file:../fitness_db
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```
### Running the Application
```bash
./gradlew bootRun
```
### Testing the Rate Limit
Register a basic app, then try to fetch tracker data twice in less than one second:
```bash
# First request (Returns 200 OK)
curl -H "X-API-Key: YOUR_API_KEY" http://localhost:8080/api/tracker

# Second request immediate after (Returns 429 Too Many Requests)
curl -H "X-API-Key: YOUR_API_KEY" http://localhost:8080/api/tracker
```
## 📂 Project Structure
```plaintext
fitnesstracker/
├── config/       # SecurityConfig, ApiKeyFilter
├── controller/   # REST Controllers (Developer, Application, Fitness)
├── entity/       # JPA Entities (Developer, Application, FitnessRecord)
├── repository/   # Spring Data JPA Repositories
└── util/         # Secure Key Generation logic
```
