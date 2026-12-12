# LLD 4 — Splitwise / Expense Sharing

## Problem
Design a group expense application. A user records an expense, identifies who paid, chooses participants and a split rule, and the system calculates who owes whom.

## Requirements implemented
- Register users.
- Record an expense and payer.
- Support equal, exact and percentage splits.
- Validate that shares sum to the total expense.
- Calculate each user's net balance.
- Produce a simplified set of settlement transfers.

## Main classes
| Type | Responsibility |
|---|---|
| `User` | Person participating in expenses |
| `Expense` | Payer, amount, description and computed shares |
| `Split` | One participant's share of one expense |
| `SplitStrategy` | Common contract for splitting algorithms |
| `EqualSplit` | Divides total equally, distributing remainder paise |
| `ExactSplit` | Uses explicitly supplied share amounts |
| `PercentageSplit` | Calculates shares from percentages |
| `ExpenseService` | Validates and records expenses; calculates balances |
| `Settlement` | Represents a suggested payment from debtor to creditor |

## Core accounting rule
For each expense, add the full amount to the payer's net balance, then subtract each participant's share. A positive balance means the user should receive money; a negative balance means the user owes money. If the payer is also a participant, their own share is subtracted from the amount they paid.

## Design concepts
- **Strategy Pattern:** the expense service can accept any implementation of `SplitStrategy`.
- **Immutable records:** `Split` and `Settlement` are Java records.
- **Money precision:** represent rupees as integer paise (`long`) to avoid floating-point rounding.
- **Greedy settlement:** repeatedly match one debtor with one creditor and transfer the smaller outstanding balance. This creates a valid settlement, though it is not guaranteed to find the mathematically minimum number of transfers in every case.

## Important edge cases
- No participants or duplicate participants.
- Negative shares or percentages.
- Percentages that do not total 100.
- Exact shares that do not total the expense.
- An unregistered payer or participant.
- Remainder paise after equal division.

## Production considerations
A production Splitwise-like system also needs group membership, expense edits/deletes, payment/settlement records, currency support, audit history, authorization, and concurrency-safe balance updates. For multi-currency expenses, exchange-rate snapshots and currency-aware balances are required. Consider deriving balances from immutable ledger entries rather than storing only mutable totals.

## Compile and run
```bash
javac Splitwise.java
java Splitwise
```
