package api

import (
	"encoding/json"
	"log"
	"net/http"
	"strings"

	"github.com/Sakaar-Sen/sms-receiver/database"
)

func GetUserMessages(w http.ResponseWriter, r *http.Request) {
	log.Printf("Received request: %s %s", r.Method, r.URL.Path)

	if r.Method != http.MethodGet {
		log.Printf("Method not allowed: %s", r.Method)
		http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
		return
	}

	// Extract user_id from path: /v1/user/{user_id}/messages
	path := strings.TrimPrefix(r.URL.Path, "/v1/user/")
	parts := strings.Split(path, "/")
	if len(parts) < 2 || parts[1] != "messages" {
		log.Printf("Invalid path format: %s", r.URL.Path)
		http.Error(w, "Invalid path", http.StatusBadRequest)
		return
	}
	userID := parts[0]
	log.Printf("Extracted userID: %s", userID)

	if userID == "" {
		log.Printf("Empty user ID in request")
		http.Error(w, "User ID is required", http.StatusBadRequest)
		return
	}

	doc, err := database.GetEventsByUser(userID)
	if err != nil {
		log.Printf("User not found in database: %s, error: %v", userID, err)
		http.Error(w, "User not found", http.StatusNotFound)
		return
	}

	log.Printf("Returning %d messages for user: %s", len(doc.Messages), userID)
	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(doc.Messages)
}
