package config

// Kafka configuration
const (
	KafkaBroker  = "localhost:29092"
	KafkaTopic   = "SmsEventStore"
	KafkaGroupID = "sms-receiver-group"
)

// MongoDB configuration
const (
	MongoURI        = "mongodb://localhost:27017"
	MongoDatabase   = "sms_events"
	MongoCollection = "events"
)
