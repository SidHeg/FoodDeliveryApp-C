# Payment & Checkout System
## Software Requirements Specification

| Field | Value |
|---|---|
| Document ID | SRS-PAY-001 |
| Version | 1.0 |
| Date | March 28, 2026 |
| Package | `edu.classproject.payment` |
| Status | Final – Class Project |

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional and non-functional requirements for the Payment and Checkout module of the class mini-project. The document describes all classes, interfaces, dependencies, and behavioural constraints that must be satisfied by the implementation.

### 1.2 Scope
The system provides a payment processing subsystem for an educational e-commerce application. It exposes a clean interface (`PaymentService`) backed by a mock implementation, operates on typed monetary values (`Money`), returns structured results (`PaymentResult`), resolves pricing rules (`Pricing`), and authenticates callers via a `User` identity.

### 1.3 Definitions and Acronyms

| Term | Definition |
|---|---|
| SRS | Software Requirements Specification |
| FR | Functional Requirement |
| NFR | Non-Functional Requirement |
| API | Application Programming Interface |
| TXN | Transaction – a unique payment event identifier |
| Mock | A test-double implementation that simulates real payment processing |
| Record | An immutable Java data class (introduced in Java 16) |

### 1.4 Package
All classes reside in the package `edu.classproject.payment`, with value objects shared from `edu.classproject.common`.

---

## 2. System Overview

### 2.1 System Description
The payment module is responsible for validating payment requests, generating unique transaction identifiers, computing final payable amounts based on pricing rules, and returning a structured result indicating success or failure. It is intentionally decoupled from UI and persistence layers, communicating exclusively through well-defined interfaces.

### 2.2 Key Actors
- **User** – An authenticated individual initiating a payment; identified by a unique `userId`.
- **Payment System** – The subsystem that processes payment requests.
- **Pricing Engine** – Computes the final payable amount including tax.
- **Developer / Tester** – Uses `MockPaymentService` during development and testing.

### 2.3 System Context

| Class / Interface | Type | Depends On |
|---|---|---|
| `User` | Class | `PaymentService` |
| `Pricing` | Class | `Money`, `PaymentService` |
| `PaymentService` | Interface | `Money`, `PaymentResult` |
| `MockPaymentService` | Class | `PaymentService`, `PaymentResult`, `Money`, `IdGenerator` |
| `PaymentResult` | Record | — |
| `Money` | Record | — |
| `IdGenerator` | Utility | — |

---

## 3. Class Specifications

### `PaymentService` «interface»
The central contract for all payment processors. Any class that handles payments must implement this interface. Decouples callers from concrete payment logic, enabling substitution of mock or real implementations.

| Fields | Methods |
|---|---|
| *(none – interface only)* | `+ processPayment(userId: String, amount: Money) : PaymentResult` |

---

### `MockPaymentService` «class» implements `PaymentService`
A test double for `PaymentService` used during development. Returns `PaymentResult.approved()` for valid amounts and `PaymentResult.declined()` when the amount is zero or negative. Stateless – safe for concurrent use.

| Fields | Methods |
|---|---|
| *(no fields)* | `+ processPayment(userId: String, amount: Money) : PaymentResult` «@Override»<br>// validates `amount > 0`<br>// delegates ID generation to `IdGenerator.nextId("TXN")` |

---

### `PaymentResult` «record»
An immutable value object (Java record) encapsulating the outcome of a payment attempt. Static factory methods enforce two canonical states: approved (`success=true`, `transactionId` set) and declined (`success=false`, `transactionId=null`).

| Fields | Methods |
|---|---|
| `- success : boolean` | `+ approved(transactionId: String) : PaymentResult` «static» |
| `- transactionId : String` | `+ declined(reason: String) : PaymentResult` «static» |
| `- message : String` | `+ success() : boolean` |
| | `+ transactionId() : String` |
| | `+ message() : String` |

---

### `Money` «record» – `edu.classproject.common`
A precision-safe, immutable representation of a monetary amount. Uses `BigDecimal` to avoid floating-point rounding errors. Shared across the common package.

| Fields | Methods |
|---|---|
| `- amount : BigDecimal` | `+ amount() : BigDecimal` |
| `- currency : String` | `+ currency() : String` |

---

### `Pricing` «class»
Encapsulates pricing rules for a payable item or service. The `finalAmount()` method computes the total charge inclusive of the applicable tax rate and returns a new `Money` instance. Depends on `Money` and feeds its result into `PaymentService`.

| Fields | Methods |
|---|---|
| `- baseAmount : Money` | `+ getBaseAmount() : Money` |
| `- currency : String` | `+ getTaxRate() : BigDecimal` |
| `- taxRate : BigDecimal` | `+ finalAmount() : Money` |

---

### `User` «class»
Represents an authenticated user initiating a payment. The `userId` field is passed directly to `PaymentService.processPayment()` to associate the transaction with a specific account.

| Fields | Methods |
|---|---|
| `- userId : String` | `+ getUserId() : String` |
| `- name : String` | `+ getName() : String` |
| `- email : String` | `+ getEmail() : String` |

---

### `IdGenerator` «utility class» – `edu.classproject.common`
A thread-safe utility that generates sequential, prefixed unique identifiers. Used by `MockPaymentService` to produce transaction IDs of the form `TXN-XXXXXXXX`. Uses `AtomicLong` to guarantee uniqueness under concurrent access.

| Fields | Methods |
|---|---|
| `- counter : AtomicLong` «static» | `+ nextId(prefix: String) : String` «static»<br>// returns e.g. `"TXN-00000001"` |

---

## 4. Functional Requirements

### 4.1 Payment Processing

| ID | Priority | Requirement |
|---|---|---|
| FR-01 | High | The system SHALL expose a `PaymentService` interface with a single `processPayment(userId, amount)` method. |
| FR-02 | High | The system SHALL reject any payment where `amount` is zero or negative and return `PaymentResult.declined()` with an appropriate message. |
| FR-03 | High | The system SHALL return `PaymentResult.approved()` with a unique transaction ID for every valid payment request. |
| FR-04 | High | Transaction IDs SHALL be generated by `IdGenerator.nextId("TXN")` and SHALL be globally unique within a session. |
| FR-05 | Medium | The system SHALL accept the `userId` from a `User` object and associate it with the payment transaction. |

### 4.2 Pricing

| ID | Priority | Requirement |
|---|---|---|
| FR-06 | High | The `Pricing` class SHALL compute a `finalAmount()` that applies the configured `taxRate` to the `baseAmount`. |
| FR-07 | High | All monetary values SHALL be represented as `Money` records using `BigDecimal` to ensure precision. |
| FR-08 | Medium | The `Pricing` class SHALL expose `getBaseAmount()` and `getTaxRate()` accessors for transparency. |

### 4.3 User Identity

| ID | Priority | Requirement |
|---|---|---|
| FR-09 | High | Every payment request SHALL be associated with a `userId` obtained from a `User` instance. |
| FR-10 | Medium | The `User` class SHALL provide `getName()` and `getEmail()` accessors for display and logging purposes. |

### 4.4 Result Handling

| ID | Priority | Requirement |
|---|---|---|
| FR-11 | High | `PaymentResult` SHALL be immutable; all fields are set at construction time via static factory methods only. |
| FR-12 | High | An approved `PaymentResult` SHALL always contain a non-null `transactionId`. |
| FR-13 | High | A declined `PaymentResult` SHALL always contain a null `transactionId` and a non-empty reason message. |

---

## 5. Non-Functional Requirements

### 5.1 Correctness

| ID | Priority | Requirement |
|---|---|---|
| NFR-01 | High | `MockPaymentService` SHALL correctly implement all methods declared by `PaymentService`. |
| NFR-02 | High | Money arithmetic MUST use `BigDecimal`; floating-point types (`float`, `double`) are prohibited. |

### 5.2 Extensibility

| ID | Priority | Requirement |
|---|---|---|
| NFR-03 | High | A real payment gateway implementation SHALL be substitutable for `MockPaymentService` without any changes to calling code (Liskov Substitution). |
| NFR-04 | Medium | All classes SHALL reside in the `edu.classproject.payment` or `edu.classproject.common` package. |

### 5.3 Thread Safety

| ID | Priority | Requirement |
|---|---|---|
| NFR-05 | Medium | `IdGenerator` SHALL be thread-safe; concurrent calls to `nextId()` SHALL never return duplicate IDs. |
| NFR-06 | Medium | `MockPaymentService` SHALL be stateless and therefore safe for concurrent use without synchronisation. |

### 5.4 Immutability

| ID | Priority | Requirement |
|---|---|---|
| NFR-07 | High | `PaymentResult` and `Money` SHALL be declared as Java records, enforcing immutability by default. |

---

## 6. Class Relationships Summary

| From | Relationship | To | Notes |
|---|---|---|---|
| `MockPaymentService` | implements | `PaymentService` | Dashed arrow + open triangle |
| `User` | uses | `PaymentService` | Passes `userId` to `processPayment()` |
| `Pricing` | uses | `PaymentService` | Supplies computed amount |
| `Pricing` | uses | `Money` | `baseAmount` field; `finalAmount()` return |
| `PaymentService` | uses | `Money` | `amount` parameter |
| `PaymentService` | uses | `PaymentResult` | Return type of `processPayment()` |
| `MockPaymentService` | uses | `PaymentResult` | Returns approved / declined instances |
| `MockPaymentService` | uses | `Money` | Validates `amount.amount() > 0` |
| `MockPaymentService` | uses | `IdGenerator` | Generates `TXN-*` transaction ID |

---

## 7. Constraints and Assumptions

### 7.1 Constraints
- The implementation MUST use Java 16 or later (required for record syntax).
- No external payment gateway or network calls are required; `MockPaymentService` is sufficient for the class project.
- All classes MUST be in the specified package hierarchy.
- `BigDecimal` MUST be used for all monetary calculations.

### 7.2 Assumptions
- A single currency is used per transaction; multi-currency conversion is out of scope.
- User authentication is handled externally; the payment module trusts the `userId` it receives.
- Tax rate is a simple multiplier (e.g. `0.18` for 18% GST); tiered or conditional tax rules are out of scope.
- `IdGenerator` resets on application restart; persistence of transaction IDs across restarts is not required.

---

## 8. Revision History

| Version | Date | Author | Changes |
|---|---|---|---|
| 1.0 | 2026-03-28 | Class Project Team | Initial release covering `PaymentService`, `MockPaymentService`, `PaymentResult`, `Money`, `Pricing`, `User`, `IdGenerator`. |
