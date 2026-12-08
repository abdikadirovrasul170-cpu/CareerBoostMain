# CareerBoost Architecture

Layered architecture:
- controller: REST endpoints
- service: business logic
- repository: database access
- model: JPA entities
- dto: API request/response objects
- security: JWT authentication
- patterns: Strategy, Factory, Observer
- exception: NotFoundException (404), ConflictException (409), handled in ApiExceptionHandler
- frontend: static HTML/JS in src/main/resources/static, served by Spring Boot at /

Main entity: Resume. Each resume belongs to one AppUser.
Roles: CANDIDATE (manages own resumes) and EMPLOYER (views/searches all resumes).
