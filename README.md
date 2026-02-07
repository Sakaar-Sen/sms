# SMS Service - Event-Driven Architecture

A microservices-based SMS notification system.


## 📂 Project Structure

| Directory | Technology | Description |
|-----------|------------|-------------|
| `sms-sender/` | Spring Boot (Java 17) | REST API, Kafka producer |
| `sms-receiver/` | Go 1.19+ | REST API, Kafka consumer, MongoDB storage |
| `misc/` | Docker Compose + Flask | Infrastructure services & mock 3P provider |

## 📡 API Reference

### SMS Sender Service (Spring Boot)

**Base URL:** `http://localhost:8080`

#### Send SMS

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/v1/sms/send` | Send an SMS message |

**Request Body:**
```json
{
  "phoneNumber": "+919876543210",
  "message": "Your message here"
}
```

**Success Response (200 OK):**
```json
{
  "status": "SUCCESS",
  "message": "SMS sent successfully"
}
```

**Error Responses:**

| Status Code | Description |
|-------------|-------------|
| `403 Forbidden` | Phone number is blocked in Redis |
| `502 Bad Gateway` | Third-party SMS delivery failed |
| `503 Service Unavailable` | Cannot connect to 3P service |
| `500 Internal Server Error` | Unexpected server error |

NOTE: As it was not mentioned how redis data is populated, spring boot puts "123" as blocked phone number in redis. This is for testing purposes only.

---

### SMS Receiver Service (Go)

**Base URL:** `http://localhost:5001`

#### Get User Message History

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/v1/user/{phoneNumber}/messages` | Retrieve SMS history for a phone number |

**Example:**
```
GET /v1/user/+919876543210/messages
```

**Response (200 OK):**
```json
[
  {
    "message": "Your message here",
    "status": "SUCCESS",
    "createdAt": "2026-01-01T16:20:00Z"
  }
]
```

---

## 🚀 Quick Start Guide

### Prerequisites

- **Docker & Docker Compose** — for Redis, Kafka, Zookeeper, MongoDB
- **Python 3.x** — for the Flask mock service
- **Go 1.19+** — for the SMS Receiver service
- **Java 17+ & Maven** — for the SMS Sender service

---

### Step 1: Start Infrastructure (Docker)

Start Redis, Kafka, Zookeeper, MongoDB, and Kafka UI:

```bash
cd misc
docker-compose up --build -d
```

> **Services started:**
> - Redis: `localhost:6379`
> - Kafka: `localhost:29092`
> - Zookeeper: `localhost:22181`
> - MongoDB: `localhost:27017`
> - Kafka UI: `http://localhost:8090`


### Step 2: Start Mock 3rd Party Service (Flask)

This Flask app simulates an external SMS provider:

```bash
cd misc
pip install flask
flask run
```

> **Mock service runs on:** `http://localhost:5000/api/sms`

---

### Step 3: Start SMS Receiver (Go)

The receiver consumes Kafka events and stores them in MongoDB:

```bash
cd sms-receiver
go run main.go
```

> **Receiver runs on:** `http://localhost:5001`

---

### Step 4: Start SMS Sender (Spring Boot)

The sender exposes the REST API and publishes events to Kafka:

```bash
cd sms-sender
./mvnw spring-boot:run
```

> **Sender runs on:** `http://localhost:8080`

---


## 📋 Data Models

### Kafka Event (JSON)

```json
{
  "phoneNumber": "+919876543210",
  "message": "Hello from SMS service!",
  "status": "SUCCESS",
  "createdAt": "2026-01-01T16:20:00Z"
}
```

### MongoDB Document

```json
{
  "_id": "+919876543210",
  "messages": [
    {
      "message": "Hello from SMS service!",
      "status": "SUCCESS",
      "createdAt": "2026-01-01T16:20:00Z"
    }
  ]
}
```

