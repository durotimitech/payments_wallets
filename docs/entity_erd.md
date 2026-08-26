```mermaid
erDiagram
    WALLETS {
        uuid id PK
        uuid user_id FK
        numeric balance
        date created_at
        date updated_at
    }
```