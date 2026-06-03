# Complete API Endpoints Documentation

This document lists ALL endpoints available in the Mobile Banking Transfer API system with both V1 and V2 versions.

## 📋 Endpoint Summary

- **Base Endpoints**: 5 endpoints (legacy, no version prefix)
- **V1 Versioned Endpoints**: 5 endpoints (`/v1` prefix)  
- **V1 Transfer Endpoints**: 1 endpoint (`/v1/transfer`)
- **V2 Versioned Endpoints**: 7 endpoints (`/v2` prefix)
- **V2 Transfer Endpoints**: 1 endpoint (`/v2/transfer`)
- **V2 Info Endpoints**: 2 endpoints (`/v2` - InfoController)

**Total: 21+ endpoints**

---

# 🔴 Base Endpoints (Legacy - No Version Prefix)

## Base Path: `/getInfo`

### 1. Get Bank List
- **Endpoint:** `POST /getInfo/bankList`
- **Description:** Retrieve list of supported banks
- **Controller:** `AccountController`
- **Authentication:** Required
- **Request:** 
  - `requestId`
  - `token`
  - `signHash`

### 2. Get Destination Account
- **Endpoint:** `POST /getInfo/destAccount`
- **Description:** Get destination account details
- **Controller:** `AccountController`
- **Transaction Types:** TRF, P2P
- **Request:** 
  - `requestId`
  - `destBankCode`
  - `txnType`
  - `destAccountNo`
  - `sourceCurrency`

### 3. Get Destination Account P2P
- **Endpoint:** `POST /getInfo/destAccountP2p`
- **Description:** Get destination account for P2P (JDB only)
- **Controller:** `AccountController`
- **Transaction Type:** P2P
- **Request:** Same as destAccount

### 4. Verify Transaction by Reference Number
- **Endpoint:** `POST /getInfo/verifyByRefNo`
- **Description:** Get transaction history by reference
- **Controller:** `AccountController`
- **Request:**
  - `requestId`
  - `refNo`

### 5. Create Transfer Transaction
- **Endpoint:** `POST /transfer`
- **Description:** Create a transfer (base version)
- **Controller:** `TransferController`
- **Support:** JDB & Inter-bank (LAPNET)
- **Request:**
  - `txnType`
  - `sourceCustNo`
  - `sourceAccountNo`
  - `destAccountNo`
  - `txnAmount`

---

# 🔵 V1 Versioned Endpoints

## Base Path: `/v1/getInfo`

### 1. Get Bank List (V1)
- **Endpoint:** `POST /v1/getInfo/bankList`
- **Description:** Get bank list (V1 format)
- **Controller:** `AccountControllerV1`
- **Differences:** Enhanced error handling, logging

### 2. Get Destination Account (V1)
- **Endpoint:** `POST /v1/getInfo/destAccount`
- **Description:** Get destination account (V1 format)
- **Controller:** `AccountControllerV1`
- **Features:** Multi-language support (EN, LA, TH, CN, RU)

### 3. Get Destination Account P2P (V1)
- **Endpoint:** `POST /v1/getInfo/destAccountP2p`
- **Description:** Get P2P destination (V1 format)
- **Controller:** `AccountControllerV1`
- **Supports:** School payments, Tax payments, Land tax, Insurance

### 4. Verify Transaction by Reference Number (V1)
- **Endpoint:** `POST /v1/getInfo/verifyByRefNo`
- **Description:** Get transaction history (V1 format)
- **Controller:** `AccountControllerV1`
- **Support:** Multiple payment types (ELP, WTP, TXP, QRP)

### 5. Create Transfer Transaction (V1)
- **Endpoint:** `POST /v1/transfer`
- **Description:** Create transfer (V1 version)
- **Controller:** `TransferControllerV1`
- **Features:**
  - Duplicate request detection
  - Multi-language support
  - Telegram notifications
  - Bank name in response
  - Enhanced error handling

---

# 💎 V2 Account Info Endpoints

## Base Path: `/v2/getInfo`

### 1. Get Bank List (V2)
- **Endpoint:** `POST /v2/getInfo/bankList`
- **Description:** Get bank list (V2 format)
- **Controller:** `AccountControllerV2`
- **Response Format:** New V2 structure

### 2. Get Destination Account (V2)
- **Endpoint:** `POST /v2/getInfo/destAccount`
- **Description:** Get destination account (V2 format)
- **Controller:** `AccountControllerV2`
- **New Fields:** displayName, bankCode, bankName

### 3. Get Destination Account P2P (V2)
- **Endpoint:** `POST /v2/getInfo/destAccountP2p`
- **Description:** Get P2P destination (V2 format)
- **Controller:** `AccountControllerV2`
- **Same As:** destAccount with P2P focus

### 4. Verify Transaction by Reference Number (V2)
- **Endpoint:** `POST /v2/getInfo/verifyByRefNo`
- **Description:** Get transaction history (V2 format)
- **Controller:** `AccountControllerV2`
- **Response:** New V2 structure

---

# 🟢 V2 Info Controller Endpoints

## Base Path: `/v2`

### 1. Get Transfer Purposes
- **Endpoint:** `POST /v2/purposes`
- **Description:** Get available transfer purposes
- **Controller:** `InfoController`
- **Languages:** EN, LO, TH, CN, RU, etc.
- **Request:**
  - `requestId`
  - `language`
- **Response:** Array of purpose objects with code, name, description

### 2. Get Fee and Exchange Rate
- **Endpoint:** `POST /v2/feeAndrate`
- **Description:** Calculate fees and exchange rates
- **Controller:** `InfoController`
- **Features:**
  - Multi-currency support (LAK, USD, THB, CNY)
  - Daily quota calculation
  - Per-transfer limits
  - Fixed & percentage fees
  - Exchange rates
- **Request:**
  - `type`: TRF
  - `source`: {cif, number, currency}
  - `destination`: {number, bankCode, currency}
- **Response:** Daily quota, transfer limits, fees, rates

---

# 🟠 V2 Transfer Endpoint

## Base Path: `/v2`

### Create Transfer Transaction (V2)
- **Endpoint:** `POST /v2/transfer`
- **Description:** Create transfer (V2 format)
- **Controller:** `TransferControllerV2`
- **Support:** JDB & Inter-bank (LAPNET)
- **New Features:**
  - Structured nested request format
  - New response structure with `tx` object
  - TopupTD service support
  - Better error handling
  - Conflict detection (409)
  - Automatic transaction reversal
  - Telegram notifications
- **Request Structure:**
  ```
  - requestId
  - type: TRF
  - language: EN
  - externalReference
  - source: {cif, number, currency, displayName, bankCode, bankName}
  - destination: {cif, number, currency, displayName, bankCode}
  - amount: {amount, currency}
  - fee: {amount, currency}
  - purpose
  - imgUrl
  ```
- **Response Structure:**
  ```
  - tx:
    - referenceNumber
    - externalReference
    - type
    - source: Full details
    - destination: Full details
    - amount: {amount, currency}
    - fee: {amount, currency}
    - lcyAmount: {amount, currency}
    - lcyFee: {amount, currency}
    - purpose
    - time
  ```

---

# 📊 Endpoint Grouping by Purpose

## Bank Operations
- `/getInfo/bankList` (base)
- `/v1/getInfo/bankList` (v1)
- `/v2/getInfo/bankList` (v2)

## Account Operations
- `/getInfo/destAccount` (base)
- `/getInfo/destAccountP2p` (base)
- `/v1/getInfo/destAccount` (v1)
- `/v1/getInfo/destAccountP2p` (v1)
- `/v2/getInfo/destAccount` (v2)
- `/v2/getInfo/destAccountP2p` (v2)

## Transaction History
- `/getInfo/verifyByRefNo` (base)
- `/v1/getInfo/verifyByRefNo` (v1)
- `/v2/getInfo/verifyByRefNo` (v2)

## Transfer Operations
- `/transfer` (base)
- `/v1/transfer` (v1)
- `/v2/transfer` (v2)

## Fee & Rate Information
- `/v2/feeAndrate` (v2 only)

## Purpose Information
- `/v2/purposes` (v2 only)

---

# 🔐 Authentication Details

All endpoints require:
1. **requestId**: Unique identifier per request
2. **token**: JWT or security token
3. **signHash**: SHA-256 hash of request data

---

# 📱 Response Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Request successful |
| 400 | Bad Request - Invalid parameters |
| 401 | Unauthorized - Auth failed |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Duplicate request |
| 503 | Service Unavailable |

---

# 🌍 Supported Languages

- EN - English
- LA - Lao
- TH - Thai
- CN - Chinese
- RU - Russian
- LO - Lao (alternative code)

---

# 💱 Supported Currencies

- LAK - Lao Kip
- USD - US Dollar
- THB - Thai Baht
- CNY - Chinese Yuan

---

# 🏦 Supported Banks

| Code | Name | Country |
|------|------|---------|
| JDB | JDB Bank | Laos |
| Other | Various banks | (via LAPNET) |

---

# 📝 Transaction Types

| Type | Description | Support |
|------|-------------|---------|
| TRF | Transfer | JDB + Inter-bank |
| P2P | Peer-to-Peer | JDB only |
| QRP | QR Payment | JDB |
| ELP | Electricity | JDB |
| WTP | Water | JDB |
| TXP | Tax | JDB |

---

# 🔄 Data Flow by Version

## Base Version Flow
1. Get Bank List → Get Destination Account → Transfer
2. Verify by Reference Number

## V1 Version Flow
1. Get Bank List → Get Destination Account → Transfer V1
2. Verify by Reference Number V1
3. Enhanced with multi-language & notifications

## V2 Version Flow
1. Get Bank List V2
2. Get Purposes (new)
3. Get Fee & Rate (new)
4. Get Destination Account V2
5. Transfer V2 (new structured format)
6. Verify by Reference Number V2

---

# ⚙️ Controller Breakdown

## AccountController (Base)
- `/getInfo/bankList`
- `/getInfo/destAccount`
- `/getInfo/destAccountP2p`
- `/getInfo/verifyByRefNo`

## TransferController (Base)
- `/transfer`

## AccountControllerV1 (`/v1/getInfo`)
- `/v1/getInfo/bankList`
- `/v1/getInfo/destAccount`
- `/v1/getInfo/destAccountP2p`
- `/v1/getInfo/verifyByRefNo`
- School payments support
- Land tax support
- Insurance support

## TransferControllerV1 (`/v1`)
- `/v1/transfer`

## AccountControllerV2 (`/v2/getInfo`)
- `/v2/getInfo/bankList`
- `/v2/getInfo/destAccount`
- `/v2/getInfo/destAccountP2p`
- `/v2/getInfo/verifyByRefNo`

## InfoController (`/v2`)
- `/v2/purposes`
- `/v2/feeAndrate`

## TransferControllerV2 (`/v2`)
- `/v2/transfer`

---

# 🔗 Migration Path

### Base → V1
- Same endpoints with `/v1` prefix
- Better error handling
- Multi-language support
- Telegram notifications

### V1 → V2
- Structured nested JSON format
- New endpoints: `/v2/purposes`, `/v2/feeAndrate`
- Better fee calculation
- TopupTD support
- Conflict detection
- Enhanced response structure

---

# 📌 Key Differences

## Base vs V1
- Multi-language support
- Improved logging
- Bank name in response
- Better error messages

## V1 vs V2
- Completely restructured request/response format
- New fee calculation endpoints
- Purpose lookup endpoint
- Better organization with nested objects
- TopupTD service integration
- Conflict detection (409)
- Better error codes

---

# 🚀 Best Practices

1. **Use V2 for new implementations** - Has latest features
2. **Handle duplicate requests** - V1/V2 check for duplicate requestId
3. **Include language parameter** - Support multi-language
4. **Validate amounts** - Check against daily limits
5. **Use HTTPS** - Secure communication
6. **Implement timeout** - Handle slow responses
7. **Log all requests** - For auditing
8. **Handle reversals** - For failed LAPNET transfers

---

# 📞 Support

For more details, refer to:
- README.md - Overview and setup
- Individual controller files for implementation details
- API_ENDPOINTS.md (this file) - Complete endpoint list
