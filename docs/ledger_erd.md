```mermaid
erDiagram
    LEDGER_ACCOUNTS ||--o{ LEDGER_ENTRIES : "has"
    LEDGER_TRANSACTIONS ||--o{ LEDGER_ENTRIES : "contains"

    LEDGER_ACCOUNTS {
        uuid id PK
        string name
        string category
        string normality
        date createdAt
        date updatedAt
    }

    LEDGER_TRANSACTIONS {
        uuid id PK
        string type
        string description
        string source_transaction
    }

    LEDGER_ENTRIES {
        uuid id PK
        uuid transaction_id FK
        uuid account_id FK
        string direction
        numeric amount
        date createdAt
        date updatedAt
    }
```