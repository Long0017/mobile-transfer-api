# Mobile Banking Transfer API V2

## Overview
This project is a Java-based Spring Boot application that provides RESTful API endpoints for mobile banking transfer operations. It supports peer-to-peer (P2P) transfers, inter-bank transfers (via LAPNET), fee calculations, exchange rates, and transaction management.

**API Version:** v2

## Prerequisites
- Java 11 or higher
- Maven 3.6.0 or higher
- Spring Boot 3.x
- Active Internet connection (for LAPNET and third-party integrations)

## How to Run
1. Clone the repository:
   ```sh
   git clone <repository-url>
   cd <repository-directory>
   ```

2. Build the project:
   ```sh
   mvn clean install
   ```

3. Run the application:
   ```sh
   mvn spring-boot:run
   ```

   The application will start on the default port (typically `http://localhost:8080`)

## How to Build
To build the project, use the following Maven command:
```sh
mvn clean package
```

---

# API Documentation

## 📌 Quick Navigation

For a **complete list of all endpoints** (21+ endpoints across all versions), see: **[API_ENDPOINTS.md](API_ENDPOINTS.md)**

### Endpoint Summary by Version:
- **Base Endpoints** (`/getInfo`, `/transfer`): 5 endpoints
- **V1 Endpoints** (`/v1/getInfo`, `/v1/transfer`): 6 endpoints  
- **V2 Endpoints** (`/v2/getInfo`, `/v2/transfer`, `/v2` InfoController): 10 endpoints

## Base URL
```
http://localhost:8080
```

## Authentication
All endpoints require authentication through:
- **Token**: JWT or security token (in headers)
- **Request ID**: Unique identifier for each request (in request body)
- **Data Verification**: SHA-256 hash verification of request data

## Response Format

### Success Response
```json
{
  "requestId": "unique-request-id",
  "status": "SUCCESS",
  "data": {
    // Response data
  }
}
```

### Error Response
```json
{
  "requestId": "unique-request-id",
  "status": "ERROR",
  "errorCode": "ERROR_CODE",
  "message": "Error message description"
}
```

---

## V1 API Endpoints (Legacy)

### 1. Get Bank List
**Endpoint:** `POST /getInfo/bankList`

**Description:** Retrieve list of supported banks for transfers

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash"
}
```

**Response:**
```json
{
  "bankList": [
    {
      "bankCode": "JDB",
      "bankName": "JDB Bank",
      "country": "LA",
      "isActive": true
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 UNAUTHORIZED` - Invalid token or signature
- `503 SERVICE_UNAVAILABLE` - Service temporarily unavailable

---

### 2. Get Destination Account (V1)
**Endpoint:** `POST /getInfo/destAccount`

**Description:** Retrieve destination account information for transfers

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash",
  "destBankCode": "JDB",
  "txnType": "TRF",
  "destAccountNo": "1234567890",
  "sourceCurrency": "LAK",
  "exReferenceNo": "reference-123"
}
```

**Response:**
```json
{
  "destAccountInfo": [
    {
      "accountNo": "1234567890",
      "accountName": "Account Name",
      "currency": "LAK",
      "accountType": "SAVINGS",
      "custNo": "CUST001"
    }
  ],
  "sourceAccountInfo": [
    {
      "exReferenceNo": "reference-123",
      "sourceCustNo": "CUST001",
      "txnLimitPerDay": "10000000",
      "exchangeRate": [],
      "feeList": []
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `400 BAD_REQUEST` - Invalid input parameters
- `401 UNAUTHORIZED` - Authentication failed
- `404 NOT_FOUND` - Destination account not found

---

### 3. Get Destination Account P2P
**Endpoint:** `POST /getInfo/destAccountP2p`

**Description:** Retrieve destination account for peer-to-peer transfers (JDB only)

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash",
  "destBankCode": "JDB",
  "txnType": "P2P",
  "destAccountNo": "1234567890",
  "sourceCurrency": "LAK",
  "exReferenceNo": "reference-123"
}
```

**Response:** Same as Get Destination Account

**Valid Transaction Types:**
- `P2P` - Peer-to-Peer transfers (JDB accounts only)
- `TRF` - Inter-bank transfers

---

### 4. Verify Transaction by Reference Number
**Endpoint:** `POST /getInfo/verifyByRefNo`

**Description:** Retrieve transaction history by reference number

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash",
  "refNo": "TRF123456789"
}
```

**Response:**
```json
{
  "functionCode": "TRF",
  "refNo": "TRF123456789",
  "exReferenceNo": "reference-123",
  "sourceCustNo": "CUST001",
  "sourceAccountNo": "1234567890",
  "sourceAccountName": "Source Account",
  "sourceCurrency": "LAK",
  "billCurrency": "LAK",
  "txnAmount": "500000",
  "txnLcyAmount": "500000",
  "feeAmount": "5000",
  "feeLcyAmount": "5000",
  "memo": "Payment memo",
  "imgUrl": "https://example.com/receipt.jpg",
  "txnDateTime": "2024-01-15 10:30:45",
  "billNo": "987654321",
  "billName": "Destination Account",
  "billCode": "JDB"
}
```

**Supported Function Codes:**
- `TRF` - Transfer
- `P2P` - Peer-to-Peer
- `QRP` - QR Payment
- `ELP` - Electricity Bill Payment
- `WTP` - Water Bill Payment
- `TXP` - Tax Payment

---

## V2 API Endpoints (New)

### 1. Get Transfer Purposes
**Endpoint:** `POST /v2/purposes`

**Description:** Retrieve available transfer purposes/reasons in specified language

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash",
  "language": "EN"
}
```

**Response:**
```json
{
  "purposes": [
    {
      "code": "001",
      "name": "Salary",
      "description": "Salary payment"
    },
    {
      "code": "002",
      "name": "Rent",
      "description": "Rent payment"
    },
    {
      "code": "003",
      "name": "Investment",
      "description": "Investment payment"
    }
  ]
}
```

**Status Codes:**
- `200 OK` - Success
- `401 UNAUTHORIZED` - Invalid authentication
- `404 NOT_FOUND` - Language not supported
- `503 SERVICE_UNAVAILABLE` - Service unavailable

---

### 2. Get Fee and Exchange Rate
**Endpoint:** `POST /v2/feeAndrate`

**Description:** Calculate transfer fees and exchange rates based on source and destination accounts

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash",
  "type": "TRF",
  "language": "EN",
  "externalReference": "ref-123",
  "source": {
    "cif": "CIF001",
    "number": "1111111111",
    "currency": "LAK"
  },
  "destination": {
    "number": "2222222222",
    "currency": "LAK",
    "bankCode": "JDB"
  }
}
```

**Response (JDB Bank Transfer):**
```json
{
  "dailyQuota": {
    "currency": "LAK",
    "amount": "50000000"
  },
  "perTransferLimit": {
    "currency": "LAK",
    "amount": "10000000"
  },
  "exchangeRates": [
    {
      "fromCurrency": "LAK",
      "toCurrency": "USD",
      "rate": "0.000048"
    }
  ],
  "fixedFees": [
    {
      "currency": "LAK",
      "atLeast": "1",
      "amount": "5000"
    }
  ],
  "percentageFees": [
    {
      "currency": "LAK",
      "atLeast": "1000000",
      "percent": "0.5"
    }
  ],
  "feeMin": {
    "currency": "LAK",
    "amount": "1000"
  },
  "feeMax": {
    "currency": "LAK",
    "amount": "500000"
  },
  "attachment": "additional-data"
}
```

**Response (Inter-bank Transfer via LAPNET):**
```json
{
  "dailyQuota": {
    "currency": "LAK",
    "amount": "50000000"
  },
  "perTransferLimit": {
    "currency": "LAK",
    "amount": "10000000"
  },
  "exchangeRates": [],
  "fixedFees": [
    {
      "currency": "LAK",
      "atLeast": "0",
      "amount": "10000"
    }
  ],
  "percentageFees": [],
  "feeMin": {
    "currency": "LAK",
    "amount": "10000"
  },
  "feeMax": {
    "currency": "LAK",
    "amount": "1000000"
  },
  "attachment": "inter-bank-data"
}
```

**Parameters:**
- `type`: Transaction type (e.g., `TRF` for Transfer)
- `language`: Response language (`EN`, `LO`)
- `source.cif`: Customer ID
- `source.number`: Source account number
- `destination.bankCode`: Destination bank code (`JDB` for JDB Bank)

**Supported Currencies:**
- `LAK` - Lao Kip
- `USD` - US Dollar
- `THB` - Thai Baht
- `CNY` - Chinese Yuan

**Status Codes:**
- `200 OK` - Success
- `400 BAD_REQUEST` - Invalid parameters or failed precondition
- `401 UNAUTHORIZED` - Authentication failed
- `503 SERVICE_UNAVAILABLE` - Service unavailable

---

## Transfer Endpoints

### 3. Create Transfer Transaction
**Endpoint:** `POST /transfer`

**Description:** Create a transfer transaction (JDB or Inter-bank via LAPNET)

**Request Body:**
```json
{
  "requestId": "unique-request-id",
  "token": "jwt-token",
  "signHash": "signature-hash",
  "txnType": "TRF",
  "exReferenceNo": "ref-123",
  "sourceCustNo": "CUST001",
  "sourceAccountNo": "1111111111",
  "sourceCurrency": "LAK",
  "destBankCode": "JDB",
  "destCustNo": "CUST002",
  "destAccountNo": "2222222222",
  "destCurrency": "LAK",
  "txnAmount": "500000",
  "memo": "Payment for services",
  "imgUrl": "https://example.com/proof.jpg",
  "purposeCode": "001"
}
```

**Success Response:**
```json
{
  "exReferenceNo": "ref-123",
  "refNo": "TRF202401150001",
  "sourceCustNo": "CUST001",
  "sourceAccountNo": "1111111111",
  "sourceAccountName": "John Doe",
  "sourceCurrency": "LAK",
  "destBankCode": "JDB",
  "destCustNo": "CUST002",
  "destAccountNo": "2222222222",
  "destAccountName": "Jane Smith",
  "destCurrency": "LAK",
  "txnAmount": "500000",
  "txnLcyAmount": "500000",
  "feeAmount": "5000",
  "feeLcyAmount": "5000",
  "memo": "Payment for services",
  "imgUrl": "https://example.com/proof.jpg",
  "txnDateTime": "2024-01-15 10:30:45"
}
```

**Validation Rules:**
- Source and destination accounts must be valid
- Source currency must be `LAK` for inter-bank transfers
- Destination bank code must be valid
- Transaction amount must comply with daily/per-transaction limits
- Security verification must pass

**Status Codes:**
- `200 OK` - Transfer created successfully
- `400 BAD_REQUEST` - Invalid input or failed precondition
- `401 UNAUTHORIZED` - Authentication failed
- `503 SERVICE_UNAVAILABLE` - Service unavailable

---

## Common Request/Response Models

### Source Account Model
```json
{
  "cif": "Customer ID",
  "number": "Account number",
  "currency": "Currency code"
}
```

### Destination Account Model
```json
{
  "number": "Account number",
  "currency": "Currency code",
  "bankCode": "Bank code"
}
```

### Fee Structure
```json
{
  "currency": "Currency code",
  "atLeast": "Minimum amount",
  "amount": "Fee amount"
}
```

### Exchange Rate
```json
{
  "fromCurrency": "Source currency",
  "toCurrency": "Target currency",
  "rate": "Exchange rate"
}
```

---

## Error Codes

| Code | Meaning | HTTP Status |
|------|---------|-------------|
| `UNAUTHORIZED` | Authentication/Authorization failed | 401 |
| `INVALID_REQUEST` | Invalid request format or parameters | 400 |
| `NOT_FOUND` | Resource not found | 404 |
| `FAILED_PRECONDITION` | Operation cannot proceed (business logic validation failed) | 400 |
| `UNAVAILABLE` | Service temporarily unavailable | 503 |
| `UNAUTHENTICATED` | Request not authenticated | 401 |

---

## Supported Currencies

- **LAK** - Lao Kip (Primary currency)
- **USD** - US Dollar
- **THB** - Thai Baht
- **CNY** - Chinese Yuan

---

## Supported Banks

| Bank Code | Bank Name | Country |
|-----------|-----------|---------|
| `JDB` | JDB Bank | Laos |
| Other codes | Inter-bank via LAPNET | Various |

---

## Transaction Types

| Type | Description | Supported Banks |
|------|-------------|-----------------|
| `TRF` | Transfer | JDB, Inter-bank |
| `P2P` | Peer-to-Peer | JDB only |
| `QRP` | QR Payment | JDB |
| `ELP` | Electricity Payment | JDB |
| `WTP` | Water Payment | JDB |
| `TXP` | Tax Payment | JDB |

---

## Security Considerations

1. **Token Validation**: All requests require valid JWT tokens
2. **Signature Verification**: Request data is verified using SHA-256 hashing
3. **Request ID Tracking**: All requests must include unique `requestId` for audit trail
4. **HTTPS**: All API calls should use HTTPS in production
5. **Rate Limiting**: Implement rate limiting on client side
6. **Data Encryption**: Sensitive data is encrypted in transit

---

## Example Usage

### Get Transfer Purposes
```bash
curl -X POST http://localhost:8080/v2/purposes \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-001",
    "token": "jwt-token",
    "signHash": "hash-value",
    "language": "EN"
  }'
```

### Get Fee and Exchange Rate
```bash
curl -X POST http://localhost:8080/v2/feeAndrate \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-002",
    "token": "jwt-token",
    "signHash": "hash-value",
    "type": "TRF",
    "language": "EN",
    "source": {
      "cif": "CIF001",
      "number": "1111111111",
      "currency": "LAK"
    },
    "destination": {
      "number": "2222222222",
      "currency": "LAK",
      "bankCode": "JDB"
    }
  }'
```

### Create Transfer
```bash
curl -X POST http://localhost:8080/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "requestId": "req-003",
    "token": "jwt-token",
    "signHash": "hash-value",
    "txnType": "TRF",
    "exReferenceNo": "ref-001",
    "sourceCustNo": "CUST001",
    "sourceAccountNo": "1111111111",
    "sourceCurrency": "LAK",
    "destBankCode": "JDB",
    "destCustNo": "CUST002",
    "destAccountNo": "2222222222",
    "destCurrency": "LAK",
    "txnAmount": "500000",
    "memo": "Test transfer",
    "imgUrl": ""
  }'
```

---

## Troubleshooting

### Issue: 401 UNAUTHORIZED
**Solution:** Verify that the JWT token is valid and not expired. Check the `signHash` calculation.

### Issue: 400 BAD_REQUEST
**Solution:** Validate all required fields are present and in correct format. Check currency codes and bank codes.

### Issue: 503 SERVICE_UNAVAILABLE
**Solution:** Service may be temporarily down. Retry after a few seconds. Check server logs for details.

### Issue: FAILED_PRECONDITION
**Solution:** Business logic validation failed. Check:
- Transaction amount is within limits
- Destination account exists
- Currency is supported
- Account types are compatible

---

## Project Structure

```
src/
├── main/java/com/jdb/mbapi/transtermbapi/
│   ├── controller/
│   │   ├── AccountController.java       (V1 endpoints)
│   │   ├── TransferController.java      (Transfer operations)
│   │   └── v2/
│   │       └── InfoController.java      (V2 endpoints)
│   ├── service/
│   ├── repository/
│   ├── model/
│   └── util/
└── resources/
    └── application.properties
```

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 2.0 | 2024-01-15 | Added V2 endpoints with fee calculation, exchange rates, and purposes |
| 1.0 | Earlier | Initial API implementation |

---

## Support

For issues or questions, please contact the development team or create an issue in the repository.
