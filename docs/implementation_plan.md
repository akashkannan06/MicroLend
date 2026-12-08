# FR12: Disbursement and Payment Gateway Integration Implementation Plan

## A. Goal and Scope
The goal of FR12 is to introduce a comprehensive, reliable, and secure disbursement and payment gateway integration workflow. It bridges the gap between approved loan applications and actual funds transfer, supporting multiple modes (NEFT/RTGS, UPI, Cash) while ensuring tight reconciliation, NACH mandate management, and penny-drop bank account validation. 

## B. SRS Requirement-by-Requirement Mapping
1. **NEFT/RTGS Disbursement**: `DisbursementTransaction` entity. Handled by `DisbursementService`. State machine implemented to track gateway responses via mock provider.
2. **Cash Disbursement**: `DisbursementTransaction` entity. Cash workflow requiring explicit branch-level approval and receipt generation.
3. **Paytm/BHIM UPI Disbursement**: `DisbursementTransaction` entity (mode = UPI). Integrated with `MockPaymentGatewayProvider`.
4. **Bulk Disbursement File**: `DisbursementBatch` entity. Generates CSV files for corporate portal uploads.
5. **EMI Collection (UPI Link)**: `UpiPaymentLink` entity. Generates expiry-bound links, delegating successful payments to FR5 `RepaymentService`.
6. **NACH Mandate Registration**: `NachMandate` entity. Tracks mandate registration and debit limits.
7. **Cash Deposit Collection / Teller**: Reuses `CashReconciliation` from FR6/FR10, aggregating new cash-based `RepaymentTransaction`s tied to branch tellers.
8. **Disbursement Reversal Workflow**: Updates `DisbursementTransaction` status to `FAILED`/`REVERSED` and allows clone-based re-initiation.
9. **Daily Reconciliation Report**: Exposes disbursement reconciliation via `ReconciliationController`, reusing FR10 aggregations.
10. **Bank Verification (Penny Drop)**: `BankAccount` entity. Mock penny drop verification blocking disbursement until successful.

## C. Existing-System Integration Analysis
- **Reuse**: 
  - `LoanApplication` and `Loan`: We will add `PENDING_DISBURSEMENT` to `LoanStatus`. When an application is approved, the loan will be created in this state. It will only become `ACTIVE` once the disbursement is `SUCCESS`. We will strictly avoid duplicating or breaking FR5 EMI/repayment/interest mathematical calculations.
  - `RepaymentTransaction` (FR5): All successful UPI link collections and NACH debits will route through existing `RepaymentService` logic to prevent duplicating repayment mathematics.
  - `CashReconciliation` (FR6): Teller day-end process will aggregate records here without duplicating reconciliation logic.
  - `AuditService`: Comprehensive logging of all transitions.
- **Extensions**:
  - Introduce `DisbursementTransaction`, `DisbursementBatch`, `BankAccount`, `UpiPaymentLink`, `NachMandate`.
  - Legitimate updates to FR5 tests to account for the new `PENDING_DISBURSEMENT` phase in the loan lifecycle.

## D. Database Design (New Entities)
1. **`BankAccount`**: `bank_account_id`, `borrower_id`, `account_number`, `ifsc_code`, `bank_name`, `verification_status` (PENDING, VERIFIED, FAILED), `penny_drop_ref`. (Sensitive banking credentials aside from standard account details will NOT be stored).
2. **`DisbursementTransaction`**: `disbursement_id`, `loan_id`, `amount`, `mode` (NEFT, RTGS, UPI, CASH), `status` (INITIATED, PENDING_VERIFICATION, PENDING_APPROVAL, PROCESSING, SUCCESS, FAILED, REVERSED, REINITIATED), `reference_number`, `bank_response`, `initiated_by`, `approved_by`.
3. **`DisbursementBatch`**: `batch_id`, `branch_id`, `generated_date`, `status` (GENERATED, PROCESSED), `file_reference`.
4. **`UpiPaymentLink`**: `link_id`, `loan_id`, `amount`, `status` (ACTIVE, PAID, EXPIRED), `link_url`, `expiry_date`.
5. **`NachMandate`**: `mandate_id`, `loan_id`, `bank_account_id`, `mandate_reference`, `status` (INITIATED, REGISTERED, FAILED, CANCELLED), `max_amount`, `frequency`.

## E. Flyway
- The next appropriate migration will be `V16__fr12_disbursement_and_payment_gateway.sql`. No existing migrations will be modified.

## F. Disbursement Lifecycle State Machine & Loan Flow
**Loan Lifecycle**:
APPLICATION APPROVED → LOAN CREATED AS PENDING_DISBURSEMENT → DISBURSEMENT VERIFICATION → DISBURSEMENT INITIATED → PROCESSING → SUCCESS → LOAN ACTIVE
Failed bank/payment transfer must NOT activate the loan. Invalid state transitions (like SUCCESS to REINITIATED) will be strictly rejected.

**Disbursement States**:
- **INITIATED**: Initial request created.
- **PENDING_VERIFICATION**: Waiting for bank penny-drop success.
- **PENDING_APPROVAL**: Specific to CASH; waiting for cashier approval.
- **PROCESSING**: Sent to payment gateway (NEFT/UPI).
- **SUCCESS**: Transfer confirmed. Loan becomes ACTIVE.
- **FAILED**: Bank/Gateway rejection.
- **REVERSED**: Manual or automated rollback.
- **REINITIATED**: New transaction supersedes the failed one.

## G. NEFT/RTGS & H. CASH DISBURSEMENT & I. UPI DISBURSEMENT
- **Provider Abstraction**: A `PaymentGatewayProvider` interface with a `MockPaymentGatewayProviderImpl` for simulation. No real integrations will be claimed.
- **Bank Verification**: Mandatory for NEFT, RTGS, and UPI. Bypassed for CASH. Unverified accounts strictly block bank-channel disbursements.
- **Cash**: Requires branch manager/loan officer approval. Generates unique receipt number.

## J. BULK NEFT
- Aggregates all `PROCESSING` NEFT/RTGS disbursements for a branch/date into a batch and generates a structured CSV format. Updates batch reference in `DisbursementTransaction`.

## K. UPI EMI COLLECTION & L. NACH
- Uses a `NotificationService` (Mock) to simulate SMS delivery of the `UpiPaymentLink`.
- Once the mock link is "paid" (via a simulation endpoint), it internally calls the exact FR5 method that processes standard repayments.
- `NachMandate` tracks lifecycle, simulating future debits via a scheduled task trigger (mock).

## M. CASH DEPOSIT / TELLER
- Teller posts cash. Tied directly into the FR6 `CashReconciliation` table allowing for standard variance tracking at the end of the day.

## N. REVERSAL / RE-INITIATION
- If a mock webhook reports a failure, the transaction enters `FAILED`.
- The user can trigger a `reinitiate` API, which creates a *new* cloned `DisbursementTransaction` and links it to the original, preventing double disbursement.
- **Failed Flow**: PROCESSING → FAILED → REINITIATION → PROCESSING → SUCCESS → ACTIVE.

## O. PENNY DROP
- A lightweight abstraction simulating API calls to a bank verification service. Blocks NEFT/RTGS/UPI if the account is not VERIFIED. Bypassed for CASH.

## P. DAILY RECONCILIATION
- Aggregates the newly tracked `DisbursementTransaction` successes/failures alongside existing `RepaymentTransaction` cash deposits.

## Q. RBAC
- **BRANCH_MANAGER / ADMIN**: Can approve Cash Disbursements, trigger Reversals, generate NEFT Batches.
- **LOAN_OFFICER**: Can initiate disbursements, create UPI links, register NACH.
- *Decision*: We will NOT invent a new `CASHIER` role, adhering to the existing `BRANCH_MANAGER` / `LOAN_OFFICER` roles as required by the architecture.

## R. Audit Logging
- Audit actions to be logged: `BANK_VERIFIED`, `DISBURSEMENT_INITIATED`, `DISBURSEMENT_APPROVED`, `DISBURSEMENT_SUCCESS`, `DISBURSEMENT_FAILED`, `NACH_REGISTERED`, `UPI_LINK_GENERATED`.

## S. API Design
1. **POST** `/api/v1/bank-accounts` -> Add bank account.
2. **POST** `/api/v1/bank-accounts/{id}/verify` -> Trigger penny drop.
3. **POST** `/api/v1/disbursements` -> Initiate disbursement.
4. **POST** `/api/v1/disbursements/{id}/approve` -> Approve cash disbursement.
5. **POST** `/api/v1/disbursements/{id}/reinitiate` -> Handle reversals.
6. **POST** `/api/v1/disbursements/bulk-neft` -> Generate batch file.
7. **POST** `/api/v1/payments/upi-link` -> Generate UPI link.
8. **POST** `/api/v1/payments/upi-link/{linkId}/simulate-payment` -> Webhook mock.
9. **POST** `/api/v1/nach-mandates` -> Register NACH.

## T. External Integrations (Genuine Limitations)
- The system heavily relies on `MockPaymentGatewayProvider`, `MockPennyDropProvider`, and `MockNotificationProvider`. No real monetary transfers, SMS, or real bank calls occur. Actual integration would require vendor credentials (e.g., Razorpay, Paytm, ICICI CIB).

## U. Testing Plan
- `DisbursementServiceTest`: Verify state transitions, blocking unverified accounts, cash approvals.
- `PaymentGatewayTest`: Validate mock behavior and UPI link generation.
- `Integration/Controller tests`: Test full flow from Bank Account creation to Successful NEFT.
- **Regression**: Execute `mvn clean test` to assure FR1-FR11 are untouched. We will legitimately update FR5 tests to account for the new `PENDING_DISBURSEMENT` phase, but will **NEVER** delete, disable, skip, or weaken existing assertions just to achieve build success.

## V. Postman Plan
- Provide exact sequential JSON payloads starting from Bank Account creation -> Penny Drop Verification -> Disbursement Initiation -> Success Mock Webhook.

## W. SRS Coverage Matrix
1. **NEFT/RTGS**: Covered via `DisbursementTransaction` and `PaymentGatewayProvider`.
2. **Cash Disbursement**: Covered via `BRANCH_MANAGER` approval workflow and receipt generation.
3. **Paytm/BHIM UPI Disbursement**: Covered via `DisbursementTransaction` (mode = UPI).
4. **Bulk Disbursement**: Covered via `DisbursementBatch` CSV generator.
5. **EMI UPI Link**: Covered via `UpiPaymentLink` entity and SMS mock.
6. **NACH Registration**: Covered via `NachMandate`.
7. **Cash Deposit**: Covered via `RepaymentTransaction` (CASH) and `CashReconciliation`.
8. **Reversal/Re-initiate**: Covered via `DisbursementTransaction` states and `/reinitiate` API.
9. **Daily Reconciliation**: Covered via reporting endpoints.
10. **Bank Verification**: Covered via `BankAccount` penny drop workflow.
