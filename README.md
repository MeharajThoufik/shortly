# Shortly - High Concurrency URL Shortener

## Tech Stack
Spring Boot | PostgreSQL | Redis | JWT

## Key Features
- Optimistic locking for concurrent short code generation
- Redis sliding window rate limiting
- Async click analytics
- JWT authentication

## How to Run
1. Clone repo
2. Start PostgreSQL and Redis 
3. Configure application.properties with your DB and Redis 
4. mvn spring-boot:run
5. API docs: http://localhost:8080/swagger-ui/index.html

---
# API Documentation

### Endpoints Overview
![Swagger UI](API_Endpoint.png)

### URL Creation Endpoint
![Create URL](URL_Creation_EndPoint.png)
