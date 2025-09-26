# 7. Microservice architecture

Date: 2024-10-07

## Status

Accepted

## Context

We need each service to be fully independent with its own database to improve modularity and fault tolerance. 
The existing service **pitas-jobs** is already implemented as a microservice.

## Decision

Adopt a microservices architecture where each service has its own independent database. 

Services will communicate via APIs, ensuring loose coupling and data independence.

## Consequences

### Positives
- **Improved fault tolerance**: A failure in one service will not affect the data or functionality of others.
- **Better scalability**: Each service can scale independently based on its specific needs (e.g., worker management or auctions).
- **Increased modularity**: Each service can evolve independently, allowing faster development and deployment cycles.

### Negatives
- **Increased complexity in data management**: Synchronizing data between services may require more effort (e.g., eventual consistency).
- **More operational overhead**: Managing multiple databases and ensuring seamless communication between services may increase infrastructure complexity.