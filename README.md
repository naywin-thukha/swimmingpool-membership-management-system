# Swimming Pool Membership Management System

A Java and Spring Boot backend for managing swimming pool memberships. Members tap an RFID card at the entrance, an ESP32 sends the card ID over Wi-Fi to the server, and the system decides instantly whether the member may enter. It also tracks payments and produces monthly revenue and financial summaries for the pool owner.

## How It Works

```
RFID card -> RC522 reader -> ESP32 --(Wi-Fi, HTTP)--> Spring Boot API -> Database
                               ^                            |
                               +---- granted / denied ------+
```

1. A member taps their RFID card on the reader.
2. The ESP32 reads the card UID and sends it to `POST /api/checkin`.
3. The backend looks up the membership and checks the rules.
4. If valid, the visit is recorded and the server replies `200`. Otherwise it replies `403` with a reason.
5. The ESP32 lights a green or red LED based on the reply.

## Membership Rules

- Each membership card is valid for **2 months** from its start date.
- Each card allows **30 visits** within that period.
- A card is rejected if it is unknown, expired, or has no visits left.

## Features

- Member registration and card assignment
- Membership plans with expiry date and visit limit
- RFID check-in with automatic visit counting
- Payment recording for new memberships and renewals
- Monthly revenue summary and other financial reports
- Visit history per member
- REST API designed for easy integration with the ESP32 and a future admin web page

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| Framework | Spring Boot, Spring Web, Spring Data JPA |
| Database | MySQL |
| Build tool | Maven |
| Hardware | ESP32 (Arduino framework), RC522 RFID reader, RFID cards |

## Hardware Wiring (RC522 to ESP32)

The RC522 runs on **3.3V only**. Do not connect it to 5V.

| RC522 pin | ESP32 pin |
|---|---|
| SDA (SS) | D5 |
| SCK | D18 |
| MOSI | D23 |
| MISO | D19 |
| RST | D22 |
| 3.3V | 3V3 |
| GND | GND |

Optional: a green LED on D25 and a red LED on D26, each through a 220 ohm resistor to GND.

## Getting Started

### Prerequisites

- JDK 17 or newer
- Maven
- MySQL
- Arduino IDE with the ESP32 board package and the MFRC522 library

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/<your-repo-name>.git
cd <your-repo-name>
```

### 2. Configure the database

Create a database, then edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/pool_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 3. Run the backend

```bash
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

### 4. Set up the ESP32

1. Wire the RC522 to the ESP32 as shown above.
2. Open the ESP32 sketch and set your Wi-Fi name, password, and server URL.
3. Use your computer's **LAN IP address** in the server URL (for example `http://192.168.1.50:8080/api/checkin`), not `localhost`.
4. Make sure the ESP32 and the server are on the same 2.4 GHz Wi-Fi network, and that port 8080 is allowed through the firewall.
5. Upload the sketch and open the Serial Monitor at 115200 baud to watch the taps.

## API Overview

### Check in

`POST /api/checkin`

Request:

```json
{ "uid": "A1B2C3D4" }
```

Response (granted, HTTP 200):

```json
{ "granted": true, "message": "Welcome", "visitsLeft": 29 }
```

Response (denied, HTTP 403):

```json
{ "granted": false, "message": "Membership expired", "visitsLeft": 0 }
```

## Data Model

- **Member**: id, name, phone
- **Membership**: id, member, card UID, start date, end date, visits allowed, visits used, price
- **Visit**: id, membership, check-in time
- **Payment**: id, membership, amount, paid at

## Reports

Financial reports are calculated from payment records, including:

- Total revenue per month
- Number of new and renewed memberships per month
- Average visits per membership
- Unused visits on expired cards

## Project Structure

```
src/main/java/.../
  controller/   REST controllers
  service/      Business rules (check-in, renewals, reports)
  repository/   Spring Data JPA repositories
  entity/       JPA entities
  dto/          Request and response objects
firmware/       ESP32 Arduino sketch
```

## Roadmap

- [ ] Admin web page for cashiers (register members, renew cards, view reports)
- [ ] Authentication for admin users
- [ ] API key protection for the ESP32 endpoint
- [ ] Offline fallback and retry on the ESP32
- [ ] Card replacement for lost cards
- [ ] Export reports to PDF or Excel

## Known Limitations

- Basic Mifare RFID cards can be cloned, so this system is suited to small local pools rather than high-security use.
- The ESP32 and reader should be placed in a protective case away from water splashes.

## Author

Built by [naywin-thukha](https://github.com/naywin-thukha).

## License

Add a license of your choice (for example MIT) before publishing.
