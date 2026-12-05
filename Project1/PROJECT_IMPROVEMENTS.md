# Banking Management System — Project Improvements

This document records design improvements that were added to the Banking Management System beyond the original project README. The goal is to explain what changed, why it was added, and how it is intended to work.

Keep this file updated whenever the project adopts another improvement that is not explicitly required by the original README.

---

## 1. Explicit transfer direction in transaction records

**Area:** MySQL database design  
**Table:** `transactions`  
**Addition:** `transfer_direction VARCHAR(10) NULL`

### Why this was added

The original schema records a transfer as two transaction rows with the same `transaction_reference`: one row for the sender's account and one for the receiver's account.

However, the original columns do not explicitly say which row represents money leaving an account and which represents money entering an account. The account number and balance changes can help infer this, but the transaction record itself is not self-describing.

The `transfer_direction` column makes the meaning explicit.

### How it works

A transfer creates two rows that share the same reference:

| account_number | transaction_type | amount | transaction_reference | transfer_direction |
|---:|---|---:|---|---|
| 1001 | TRANSFER | 100.00 | TXN001 | DEBIT |
| 1002 | TRANSFER | 100.00 | TXN001 | CREDIT |

- `DEBIT` means money was taken from this account (the sender).
- `CREDIT` means money was added to this account (the receiver).
- Both rows use `transaction_type = 'TRANSFER'`.
- Both rows share the same `transaction_reference`, linking them as one transfer.

For ordinary deposits and withdrawals, `transfer_direction` is `NULL` because the direction field is only needed to distinguish the two sides of a transfer.

### Database validation

The `chk_transfer_direction` CHECK constraint enforces these rules:

- A `TRANSFER` row must have direction `DEBIT` or `CREDIT`.
- A `DEPOSIT` or `WITHDRAWAL` row must have a `NULL` direction.

This helps prevent incomplete or contradictory transfer records from being inserted.

### Benefits

- Transaction history can clearly identify incoming and outgoing transfers.
- The two sides of a transfer are easier to interpret and report.
- SQL queries do not need to infer the direction from balance changes.
- The schema remains simple and retains the original three-table design.

### Implementation note

When implementing a transfer in Java, insert both transaction rows with the same reference, using `DEBIT` for the sender and `CREDIT` for the receiver. Perform both account balance updates and both transaction inserts within the same JDBC transaction, then commit. If any step fails, roll back the transaction.

---

## Improvement log

Add future improvements below using the same structure: area, change, reason, implementation details, and benefits.

