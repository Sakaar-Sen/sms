package main

import (
	"log"
	"net/http"

	"github.com/Sakaar-Sen/sms-receiver/api"
	"github.com/Sakaar-Sen/sms-receiver/database"
	"github.com/Sakaar-Sen/sms-receiver/kafka"
)

func main() {
	if err := database.Connect(); err != nil {
		log.Fatalf("Failed to connect to MongoDB: %v", err)
	}
	defer database.Disconnect()

	consumer, err := kafka.NewConsumer()
	if err != nil {
		log.Fatalf("Failed to create Kafka consumer: %v", err)
	}
	defer consumer.Close()

	go consumer.Consume()

	http.HandleFunc("/v1/user/", api.GetUserMessages)
	log.Println("SMS Receiver is running on :5001")
	http.ListenAndServe(":5001", nil)
}
