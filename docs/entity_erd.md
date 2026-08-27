```mermaid
erDiagram
    USERS ||--|| WALLETS : "has"
    
    USERS {
        uuid id PK
        string email
        string password
        string firstName
        string lastName
        string role
    }
    
    WALLETS {
        uuid id PK
        uuid user_id FK
        numeric balance
        date created_at
        date updated_at
    }
```