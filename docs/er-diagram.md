```mermaid
erDiagram
    APP_USER ||--o{ RESUME : owns
    APP_USER {
        bigint id PK
        varchar email UK
        varchar password
        varchar role
    }
    RESUME {
        bigint id PK
        varchar title
        varchar full_name
        varchar email
        text summary
        text skills
        bigint owner_id FK
    }
```
