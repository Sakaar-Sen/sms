import flask
import random

app = flask.Flask(__name__)

@app.route("/api/sms", methods=["POST"])
def send_sms():
    return flask.jsonify({"status": "Success", "message": "SMS sent successfully"})
    
   #return flask.jsonify({"status": "Failed", "message": "Failed to send SMS"})

    #return flask.jsonify()

    #return "not valid json"


if __name__ == "__main__":
    app.run(debug=True, port=5000)