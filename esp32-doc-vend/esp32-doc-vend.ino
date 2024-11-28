#include <WiFi.h>
#include <HTTPClient.h>
#include <WiFiClient.h>
#include <Arduino_JSON.h>
#include <WiFiClientSecure.h>

#define SSID "ADMIN12345"
#define PASS "ADMIN12345"
// Motor control pin
const int MOTOR_PINS[] = { 26, 25, 33, 32 };
const int IR_PINS[] = { 19, 21, 22, 23 };

void setup() {
  Serial.begin(9600);
  for (int i = 0; i < 4; i++) {
    pinMode(IR_PINS[i], INPUT_PULLUP);
    pinMode(MOTOR_PINS[i], OUTPUT);
    digitalWrite(MOTOR_PINS[i], LOW);  // Motor off initially
  }

  initWiFi();
  delay(2000);
}

void loop() {
  if (WiFi.status() == WL_CONNECTED) {
    getFromServer();
  } else {
    initWiFi();
  }

  delay(10000);  // Wait 10 seconds before next API check
}
void dispense(int index) {

  digitalWrite(MOTOR_PINS[index], HIGH);  // Motor on initially
  delay(200);
  while (true) {
    if (digitalRead(IR_PINS[index]) == 0) {
      break;
    }
    delay(10);
  }
  Serial.print("Stopped");

  digitalWrite(MOTOR_PINS[index], LOW);  // Motor off initially
  delay(20);
}
void getFromServer() {
  if (WiFi.status() == WL_CONNECTED) {
    String url = "https://codingprojects.help/api/get_values.php?id=35";
    WiFiClientSecure client;
    client.setInsecure();  // Skip SSL certificate verification (not recommended for production)

    Serial.println(url);
    HTTPClient https;
    https.begin(client, url);  // Specify the URL and client
    int code = https.GET();
    if (code == 200) {
      String payload = https.getString();
      https.end();  // Close the connection
      // Parse JSON response
      JSONVar jsonObject = JSON.parse(payload);

      if (JSON.typeof(jsonObject) == "undefined") {
        Serial.println("Parsing input failed!");
        return;
      }
      bool mToogle=false;
      for (int i = 0; i < 4; i++) {
        int action = getConvertedFieldData(jsonObject, String("field") + String(i + 1));
        if (action == 1) {
          Serial.print("Dispensing dose");
          Serial.println(i + 1);
          dispense(i);
          mToogle=true;
        }
      }
      if(mToogle){
      sendToggleRequest();
      }
    } else {
      Serial.print("HTTP GET request failed with code: ");
      Serial.println(code);
      https.end();  // Close the connection
    }
  } else {
    initWiFi();
  }
}
int getConvertedFieldData(JSONVar jsonObject, String field) {
  // Ensure json_object has the field before copying
  if (jsonObject.hasOwnProperty(field)) {
    String fieldValue = (const char*)jsonObject[field];
    // Convert string to integer
    return fieldValue.toInt();
  }
  Serial.print("'");
  Serial.print(field);
  Serial.println("' not found in the JSON response.");
  return -1;
}
void sendToggleRequest() {
  if (WiFi.status() == WL_CONNECTED) {
    String url = "https://codingprojects.help/api/set_values.php?id=35&field1=0&field2=0&field3=0&field4=0";
    WiFiClientSecure client;
    client.setInsecure();  // Skip SSL certificate verification (not recommended for production)


    HTTPClient https;
    https.begin(client, url);  // Specify the URL and client
    int code = https.GET();
    if (code == 200) {
      Serial.println("State toggled successfully");
    } else {
      Serial.println("Error toggling state: " + String(code));
    }

  } else {
    initWiFi();
  }
}

void initWiFi() {
  WiFi.mode(WIFI_STA);
  WiFi.begin(SSID, PASS);
  unsigned long s_time = millis();
  Serial.println("Connecting to WiFi ..");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print('.');
    if (millis() - s_time > 5000)
      break;
    delay(500);
  }
  Serial.print("WiFi Connected ");
  Serial.println(WiFi.localIP());
}
