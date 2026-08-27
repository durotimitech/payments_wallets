```mermaid
erDiagram
    USER ||--|| WALLET : "has"
    
    USER {
        uuid id PK
        string email
        string password
        string firstName
        string lastName
        string role
    }
    
    WALLET {
        uuid id PK
        uuid user_id FK
        numeric balance
        date created_at
        date updated_at
    }
```