# Data Ownership and Access in the PITAS System:  
**Group 4**  
**October 11, 2024**

## Introduction

Analyzing **data ownership** in the PITAS system involves understanding which services own and manage different types of data, how ownership is structured (single or joint), and how services access data they do not directly own. This analysis provides a detailed discussion of the **current implementation** of data ownership and access in the PITAS system, followed by suggestions for **potential improvements** based on best practices from the lectures.

## Current Implementation of Data Ownership in the PITAS System

In the current PITAS system, data ownership is organized by services managing specific bounded contexts. Each service exclusively owns the data it writes to and persists. Here’s the breakdown of the current ownership structure:

### Worker Pool (`pitas-workers`)
The `pitas-workers` service manages worker-related data such as registration, capabilities, and status. This data is exclusively owned by the service and is stored in a database, ensuring strong consistency for worker states (e.g., availability, registration).

**Current Implementation:**  
Worker data is persisted in the `pitas-workers` database, ensuring durability across restarts. Worker availability and capabilities are updated and stored in the database, allowing the service to retrieve worker statuses and capabilities as needed. The `pitas-workers` service also emits events to signal job-related updates:
- **Job Started Event**: Emitted when a worker starts a job.
- **Job Completed Event**: Emitted once a job is completed by a worker.

These events are consumed by the `pitas-jobs` service to update job status accordingly. This event-driven approach helps decouple services when managing job state.

### Job List (`pitas-jobs`)
The `pitas-jobs` service is responsible for managing the job list, which includes job creation, status tracking, and worker assignments. Job data is stored in a database owned by `pitas-jobs`, and the service updates job status as jobs progress through different stages (e.g., assigned, in progress, completed).

**Current Implementation:**  
The `pitas-jobs` service persists job status in its database, storing the job's lifecycle from creation to completion. It updates the status fields and also tracks the assigned worker in the `serviceProvider` field. Additionally, it listens for events emitted by `pitas-workers`, such as job start and completion events, to update the status of jobs in its database.

### Credits (`pitas-credits`)
The `pitas-credits` service is responsible for managing the credit system. Although the persistence implementation is pending, this service owns the credit-related logic and provides an endpoint for viewing credit balances.

**Current Implementation:**  
Currently, credits can be viewed via an API, but persistence and updates to the credits have not yet been implemented. Future work will focus on adding persistence for credit balances and ensuring that credit transactions are stored and updated accordingly.

## Current Implementation: Joint Data Ownership

One of the most complex aspects of data ownership in the PITAS system arises during job assignments, where multiple services interact with the same data. Both `pitas-scheduler` and `pitas-workers` need to access and modify certain aspects of the job data, such as the assignment of workers to jobs and job status updates.

### Current Implementation: Joint Ownership of Job Status and Assignment
Currently, the job assignment process is managed by both `pitas-scheduler` and `pitas-workers`, with each service accessing the same data to update the job status or worker assignments. This introduces complexity and potential inconsistencies as both services might need to synchronize their operations.

## Current Implementation: Data Access to Non-Owned Data

In the current PITAS system, services frequently need to access data managed by other services. Ensuring that this access is handled efficiently without tightly coupling services is essential for maintaining system flexibility and scalability.

### Current Implementation: Synchronous API Calls
Currently, services rely on **synchronous API calls** to retrieve non-owned data. For example, when assigning jobs, `pitas-scheduler` queries `pitas-workers` for worker availability. This model provides real-time data access but introduces runtime dependencies between services, which could result in delays or failures if one service becomes unavailable.

## Potential Improvements for the PITAS System

This section suggests potential improvements that could enhance the current data ownership and access patterns. These suggestions are drawn from best practices discussed in the lectures. However, it is important to note that these changes would require additional time and expertise to implement and might not be entirely feasible within the current scope or resources of the project.

### Fitting Solution: Worker Pool
While the event-driven approach for job status updates is already implemented, the decoupling could be further improved by extending the range of events emitted by `pitas-workers`. For instance, instead of synchronously updating worker status across multiple services, `pitas-workers` could emit additional events such as:
- **Worker Registered**: When a new worker registers in the system.
- **Worker Available**: When a worker becomes available for new jobs.

Other services, like `pitas-scheduler`, could consume these events to update their internal data stores about worker availability and registration without needing direct queries. This would further decouple services and reduce the need for synchronous API calls, promoting a more scalable architecture.

### Fitting Solution: Job List
A more fitting solution could involve splitting the responsibilities of job status management across services. While `pitas-jobs` could continue to handle core job data, certain fields related to worker assignment (e.g., `assigned_worker_id`) could be managed by `pitas-workers`, ensuring clearer service boundaries. Additionally, job assignment decisions could also be event-driven, with `pitas-jobs` emitting a "Job Assigned" event once a suitable worker is identified.

### Fitting Solution: Joint Data Ownership
The current implementation of joint ownership could be simplified by applying the **Delegate Ownership** technique. In this approach, `pitas-jobs` would retain full ownership of job-related data, including the assignment of workers, while `pitas-workers` interacts with `pitas-jobs` via events or synchronous calls. This would reduce the risk of conflicting updates while maintaining a clear separation of responsibilities between the services. `pitas-workers` could publish an event (e.g., "Worker Assigned"), and `pitas-jobs` would update the job status accordingly, ensuring eventual consistency without coupling the services too tightly.

### Fitting Solution: Data Access to Non-Owned Data
To improve decoupling, a more fitting solution is to adopt an **event-driven architecture**, where services publish and subscribe to events. For example, `pitas-workers` could emit events such as "Worker Available" or "Worker Unavailable", which `pitas-jobs` would consume to make job assignments without querying the worker service in real time. This approach improves scalability and reduces inter-service dependencies, though it requires a shift towards eventual consistency.

## Conclusion

- **Current Single Ownership**: The PITAS system currently handles single ownership well, particularly in services like `pitas-workers`, where data remains consistent within its bounded context.
- **Joint Ownership Adjustments**: The current joint ownership of job assignments could be improved using techniques like **Delegate Ownership**, ensuring clearer service boundaries and reducing conflicts.
- **Event-Driven Enhancements**: While events are already emitted by `pitas-workers` and `pitas-scheduler` for job status updates, additional events (such as worker availability) could further decouple services and reduce direct dependencies.
- **Data Access Improvements**: The current reliance on synchronous API calls for data access could be replaced with an event-driven architecture, reducing inter-service dependencies and improving scalability.

These strategies, grounded in the principles of **hexagonal architecture** and **domain-driven design**, provide a more fitting foundation for managing data ownership and access in the PITAS system, while maintaining service autonomy and scalability.
