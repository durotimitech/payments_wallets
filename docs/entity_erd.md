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
        uuid userId FK
        numeric balance
        date createdAt
        date updatedAt
    }
```