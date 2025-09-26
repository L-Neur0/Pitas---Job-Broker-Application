# 9. Event Handling in Pitas

Date: 2024-10-09

## Status  
Accepted

## Context  
The PITAS system has expanded its use of events to manage job execution and worker assignment, aiming to improve modularity and decoupling across services. Updates have been made to the **pitas-scheduler** and **pitas-workers** services to emit events for job status changes and worker assignment.

## Decision
Both the **pitas-scheduler** and **pitas-workers** services have been updated to emit events (using out-Ports) that update the status of jobs (e.g., "Assigned", "Running", "Executed"). These events also carry additional data, such as the worker ID (stored in the `serviceProvider` field) or job results (in the `outputData` field).

- **Why**: This decouples the services from directly updating the database, making the system more modular and scalable.
- **How**: Events emitted by **pitas-scheduler** and **pitas-workers** are consumed by **pitas-jobs**, which then updates the job status and stores it in the database.

### Alternatives Considered
- **Direct Database Updates**: Direct updates to the database by **pitas-scheduler** were considered but rejected due to the increased coupling between services.
## Consequences

### Positive Consequences:
- **Modular Architecture**: By emitting events instead of performing direct updates, the system becomes more modular, making it easier to scale and maintain.

### Negative Consequences:
- **Complexity in Synchronization**: Introducing more events increases the risk of race conditions and synchronization issues between services, requiring careful handling.

