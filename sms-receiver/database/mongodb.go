package database

import (
	"context"
	"log"
	"time"

	"go.mongodb.org/mongo-driver/bson"
	"go.mongodb.org/mongo-driver/mongo"
	"go.mongodb.org/mongo-driver/mongo/options"

	"github.com/Sakaar-Sen/sms-receiver/config"
	"github.com/Sakaar-Sen/sms-receiver/models"
)

var client *mongo.Client
var collection *mongo.Collection

func Connect() error {
	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()

	clientOptions := options.Client().ApplyURI(config.MongoURI)
	c, err := mongo.Connect(ctx, clientOptions)
	if err != nil {
		return err
	}

	if err := c.Ping(ctx, nil); err != nil {
		return err
	}

	client = c
	collection = client.Database(config.MongoDatabase).Collection(config.MongoCollection)

	log.Println("Connected to MongoDB successfully")
	return nil
}

func Disconnect() {
	if client != nil {
		ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
		defer cancel()
		client.Disconnect(ctx)
		log.Println("Disconnected from MongoDB")
	}
}

func SaveEvent(msg models.KafkaMessage) error {
	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer cancel()

	record := models.MessageRecord{
		Message:   msg.Message,
		Status:    msg.Status,
		CreatedAt: msg.CreatedAt,
	}

	filter := bson.M{"_id": msg.PhoneNumber}
	update := bson.M{"$push": bson.M{"messages": record}}
	opts := options.Update().SetUpsert(true)

	_, err := collection.UpdateOne(ctx, filter, update, opts)
	return err
}

func GetEventsByUser(phoneNumber string) (*models.UserSmsHistory, error) {
	ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
	defer cancel()

	var doc models.UserSmsHistory
	err := collection.FindOne(ctx, bson.M{"_id": phoneNumber}).Decode(&doc)
	if err != nil {
		return nil, err
	}

	messages := doc.Messages
	for i, j := 0, len(messages)-1; i < j; i, j = i+1, j-1 {
		messages[i], messages[j] = messages[j], messages[i]
	}

	return &doc, nil
}
