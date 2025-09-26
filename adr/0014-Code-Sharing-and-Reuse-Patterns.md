# 14. Code Sharing and Reuse Patterns in the PITAS System

Date: 2024-10-19

## Status  
Accepted

## Context  
The PITAS system, composed of microservices like `pitas-jobs`, `pitas-scheduler`, and `pitas-workers`, uses **code replication** to manage shared functionality and ensure reuse across services. This approach supports service autonomy and reduces complexity in dependency management.
This ADR outlines how we will handle code sharing in the future.

## Decision  
- **Code Replication**: Shared components, such as utility functions, configurations, domain models, and database access code, are replicated across services. This eliminates the need for shared libraries or services, ensuring that each microservice operates independently.

### Why  
- Code replication ensures independence, avoiding the need for shared libraries or external services, and simplifies version management across the system.

## Consequences  

### Positive Consequences:
- **Service Independence**: Full replication keeps services independent, allowing them to evolve without shared dependencies.
- **Simplified Maintenance**: No need for version control of shared libraries or services, reducing overall complexity.

### Negative Consequences:
- **Manual Updates:** If a change is required in replicated code, updates need to be made manually in each service, which can be time-consuming and error-prone.
- **Code Duplication:** Replicating code across multiple services can lead to duplication, increasing the risk of inconsistent implementations and making it harder to track where specific functionality is used.
