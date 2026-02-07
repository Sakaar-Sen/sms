package kafka

import (
	"encoding/json"
	"log"

	"github.com/confluentinc/confluent-kafka-go/v2/kafka"

	"github.com/Sakaar-Sen/sms-receiver/config"
	"github.com/Sakaar-Sen/sms-receiver/database"
	"github.com/Sakaar-Sen/sms-receiver/models"
)

type Consumer struct {
	consumer *kafka.Consumer
}

func NewConsumer() (*Consumer, error) {
	c, err := kafka.NewConsumer(&kafka.ConfigMap{
		"bootstrap.servers": config.KafkaBroker,
		"group.id":          config.KafkaGroupID,
		"auto.offset.reset": "latest",
	})

	if err != nil {
		return nil, err
	}

	if err := c.Subscribe(config.KafkaTopic, nil); err != nil {
		c.Close()
		return nil, err
	}

	return &Consumer{consumer: c}, nil
}

func (c *Consumer) Close() {
	c.consumer.Close()
}

func (c *Consumer) Consume() {
	log.Printf("Starting Kafka consumer for topic: %s", config.KafkaTopic)

	for {
		kafkaMsg, err := c.consumer.ReadMessage(-1)
		log.Printf("Received message in Kafka: %s", string(kafkaMsg.Value))
		if err != nil {
			log.Printf("Error reading message: %v", err)
			continue
		}

		var smsMsg models.KafkaMessage
		if err := json.Unmarshal(kafkaMsg.Value, &smsMsg); err != nil {
			log.Printf("Error parsing message: %v", err)
			continue
		}

		if err := database.SaveEvent(smsMsg); err != nil {
			log.Printf("Error saving to MongoDB: %v", err)
		} else {
			log.Printf("Saved SMS record in MongoDB: Phone=%s, Status=%s", smsMsg.PhoneNumber, smsMsg.Status)
		}
	}
}
