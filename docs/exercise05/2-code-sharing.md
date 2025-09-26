# Code Sharing and Reuse Patterns in the PITAS System

## Context
The PITAS system is built using microservices, such as `pitas-jobs`, `pitas-scheduler`, and `pitas-workers`, each responsible for different aspects of job management, scheduling, and worker allocation. In distributed systems like PITAS, **code sharing** and **reuse patterns** are critical to ensuring that common functionality (such as logging, domain models, or communication mechanisms) is not duplicated unnecessarily.

## 1. **Code Replication**

### Context
In the current system, **code replication** is used for small, static utilities or functionality that does not change often. This includes helper functions, and logging. 
For example the `common/SelfValidating.java` was copied to all services from `pitas-jobs

While code replication increases independence between services, it introduces the risk of **code duplication** and makes maintenance harder over time if the replicated code needs to be updated across multiple services.

### Decision
We will continue using **code replication** for minor, non-volatile components like utility classes or simple configuration settings. These elements are unlikely to change frequently, and replicating them avoids introducing unnecessary dependencies between services.

### Why Code Replication for Utility Functions?
- **Why**: Utility functions (e.g., logging, error handling) or simple configuration settings are often static and do not need frequent updates. Replicating this code in each service maintains the independence of services while minimizing versioning complexity.
- **How**: Utility functions will be copied between services where necessary. Since they don’t change frequently, this approach ensures that each service can remain autonomous without introducing tight coupling.

### Consequences
1. **Independence**: Each service remains independent, with no shared dependencies.
2. **Maintenance Overhead**: If a change is required in the utility code, it will need to be manually updated in each service where it is replicated.
3. **Low Risk**: Since utility code is relatively stable, the risk of introducing errors through replication is minimal.


## Status
The current architecture of the PITAS system uses **code replication** as the primary method for sharing and reusing code. This ensures that each service operates independently, with minimal maintenance complexity.
