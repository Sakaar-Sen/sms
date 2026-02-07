# End-to-End Demonstration

This walkthrough demonstrates the complete SMS flow: **Send API → 3P Service → Kafka Event → MongoDB Storage → History API**.

---

## Prerequisites

Ensure all services are running before starting (see [README.md](./README.md) for setup):

| Service | Command | Port |
|---------|---------|------|
| Docker Infra | `docker-compose up -d` (in `misc/`) | Multiple |
| Flask Mock | `python app.py` (in `misc/`) | 5000 |
| SMS Receiver | `go run main.go` (in `sms-receiver/`) | 5001 |
| SMS Sender | `./mvnw spring-boot:run` (in `sms-sender/`) | 8080 |

---

## Step 1: Send SMS via Spring Boot API

Use `curl` to send an SMS request:

```bash
curl -X POST http://localhost:8080/v1/sms/send \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "+919876543210",
    "message": "Hello from the SMS service!"
  }'
```

**Expected Response:**
```json
{
  "status": "SUCCESS",
  "message": "SMS sent successfully"
}
```

---

## Step 2: Verify 3rd Party Service Call

Check the Flask mock service terminal. You should see a log entry:

```
127.0.0.1 - - [01/Jan/2026 16:20:00] "POST /api/sms HTTP/1.1" 200 -
```

> This confirms the Spring Boot service called the mock 3P provider at `http://127.0.0.1:5000/api/sms`.

---

## Step 3: Verify Kafka Event Consumption

Check the Go service terminal for Kafka consumption logs:

```
Saved SMS record: Phone=+919876543210, Status=SUCCESS
```

> This confirms the event was consumed from Kafka and stored in MongoDB.

**Alternative:** View events in Kafka UI at `http://localhost:8090`.

---

## Step 4: Retrieve SMS History

Query the Go service to retrieve all messages for the phone number:

```bash
curl http://localhost:5001/v1/user/+919876543210/messages
```

**Expected Response:**
```json
[
  {
    "message": "This is message 1",
    "status": "SUCCESS",
    "createdAt": "2026-01-01T16:20:00Z"
  },
  {
    "message": "This is message 2",
    "status": "FAILED",
    "createdAt": "2026-01-01T16:20:00Z"
  }
]
```

---


