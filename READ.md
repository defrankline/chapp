# 💸 ChappMoney Backend

**ChappMoney** is a secure, scalable digital wallet system designed to operate as a standalone currency for both online and offline use in Tanzania 🇹🇿 — with mobile money (MNO), merchant, and bank integrations.

---

## 🔧 Tech Stack

| Layer         | Tech                         |
|---------------|------------------------------|
| Language      | Java 21+                     |
| Framework     | Spring Boot                  |
| Database      | PostgreSQL                   |
| Messaging     | RabbitMQ                     |
| Auth          | Spring Security (JWT + RBAC) |
| Config Mgmt   | Dynamic DB configs           |
| External APIs | Vodacom Daraja (STK, B2C)    |

---

## 🧩 Features

### 👤 User & Auth
- JWT Authentication (Spring Security)
- Role-Based Access Control (RBAC)
- 2FA SMS Verification (via NotificationService)
- KYC Support (National ID)
- Referral Tracking

### 💰 Wallet System
- Internal wallet per user
- Balance, freeze state, and audit trail
- Wallet-to-wallet transfers
- MNO top-up (STK Push)
- Withdrawal (B2C Push to phone)

### 💳 Payment Flows
- Merchant Purchase API
- QR/USSD Payment Support (WIP)
- Bill Payments: LUKU, DAWASA, DStv, etc.
- Scheduled payments

### 🎁 Reward Engine
- Points wallet per user
- Earn via referrals, top-up, transfers
- Redeem points into TZS (1:1 or rate-based)
- Configurable limits and rules

### 🧠 Fraud Detection
- Pluggable rule-based engine
- Fraud scoring system
- Auto-wallet freezing
- Admin override and recovery

---

## 📲 Use Cases (Android-Ready)

| Use Case                   | Endpoint                          |
|----------------------------|-----------------------------------|
| Register                   | `POST /auth/register`             |
| Login                      | `POST /auth/login`                |
| Verify 2FA Code            | `POST /auth/verify`               |
| View Balance               | `GET /wallet/balance`             |
| Transfer Funds             | `POST /wallet/transfer`           |
| View Transactions          | `GET /wallet/transactions`        |
| Top-up Wallet              | `POST /wallet/topup/initiate`     |
| Top-up Callback            | `POST /wallet/topup/webhook`      |
| Withdraw to MNO           | `POST /wallet/withdraw/initiate`  |
| Withdrawal Callback        | `POST /wallet/withdraw/webhook`   |
| Reward Balance             | `GET /rewards/balance`            |
| Redeem Rewards             | `POST /rewards/redeem`            |
| Pay Bill                   | `POST /payments/bill`             |
| Purchase (Merchant)        | `POST /payments/purchase`         |
| Schedule Payment           | `POST /payments/schedule`         |

---

## ⚙️ Dynamic Configuration (`SystemConfig` Table)

| Key                          | Description                      |
|-----------------------------|----------------------------------|
| `REWARD_REDEEM_MIN`         | Min redeemable points            |
| `REWARD_REDEEM_MAX`         | Max per redeem                   |
| `REWARD_REDEEM_DAILY_LIMIT` | Daily limit                      |
| `FRAUD_MAX_SCORE`           | Freeze wallet if score ≥ this    |
| `FRAUD_RAPID_TXN_THRESHOLD` | Max txns per min (spam rule)     |

---

## 📈 Admin Features

- View users & roles
- View fraud events
- Override false positives
- Freeze/unfreeze wallets
- View scheduled or failed payments

---

## 🧪 Development Setup

### Prerequisites
- Java 21+
- PostgreSQL
- RabbitMQ (local or remote)

### Run Locally

```bash
# Clone project
git clone https://github.com/your-org/chappmoney-backend.git
cd chappmoney-backend

# Setup DB config in application.yml

# Run app
./gradlew bootRun
