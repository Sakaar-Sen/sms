package models

import "time"

type KafkaMessage struct {
	PhoneNumber string    `json:"phoneNumber"`
	Message     string    `json:"message"`
	Status      string    `json:"status"`
	CreatedAt   time.Time `json:"createdAt"`
}
