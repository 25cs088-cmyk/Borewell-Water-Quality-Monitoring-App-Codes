from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy
from datetime import datetime

app = Flask(__name__)
app.config['SQLALCHEMY_DATABASE_DATA_URI'] = 'sqlite:///borewell.db'
db = SQLAlchemy(app)

class SensorReading(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    userId = db.Column(db.String(50), nullable=False)
    pH = db.Column(db.Float)
    turbidity = db.Column(db.Float)
    tds = db.Column(db.Float)
    timestamp = db.Column(db.DateTime, default=datetime.utcnow)

with app.app_context():
    db.create_all()

@app.route('/api/sensors/upload', methods=['POST'])
def upload_data():
    data = request.json
    reading = SensorReading(
        userId=data.get('userId'),
        pH=data.get('pH'),
        turbidity=data.get('turbidity'),
        tds=data.get('tds')
    )
    db.session.add(reading)
    db.session.commit()

    # Simple risk check logic
    if reading.pH < 6.5 or reading.pH > 8.5:
        # Here you would trigger Firebase Cloud Messaging or SMS
        print(f"ALERT: Abnormal pH detected for user {reading.userId}")

    return jsonify({"message": "Data received and logged"}), 201

@app.route('/api/sensors/<userId>/history', methods=['GET'])
def get_history(userId):
    readings = SensorReading.query.filter_by(userId=userId).order_by(SensorReading.timestamp.desc()).limit(20).all()
    return jsonify([{
        "userId": r.userId,
        "pH": r.pH,
        "turbidity": r.turbidity,
        "tds": r.tds,
        "timestamp": r.timestamp.timestamp() * 1000
    } for r in readings])

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
