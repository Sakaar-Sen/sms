package models

import "time"

// UserSmsHistory is the MongoDB document (keyed by phone number)
type UserSmsHistory struct {
	PhoneNumber string          `json:"phoneNumber" bson:"_id"`
	Messages    []MessageRecord `json:"messages" bson:"messages"`
}

// MessageRecord represents a single SMS sent to the user
type MessageRecord struct {
	Message   string    `json:"message" bson:"message"`
	Status    string    `json:"status" bson:"status"`
	CreatedAt time.Time `json:"createdAt" bson:"createdAt"`
}
