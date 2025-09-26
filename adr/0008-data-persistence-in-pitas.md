# 8.: Data Persistence in PITAS  
Date: 2024-10-09

## Status  
Accepted

## Context  
With the development of **EX04**, the PITAS system has introduced updates to improve the reliability and consistency of worker data and job status management. Key changes include:
- Adding persistence to the **pitas-workers** service.
- Extending the **pitas-jobs** service to store job statuses and other related fields (such as `serviceProvider`) in a relational database.

## Decision
We decided to use Single Ownership. 

### 1. Persistence in `pitas-workers`
We added persistence for worker data in the **pitas-workers** service to ensure that registered workers are reliably stored in a database and can be retrieved or updated later.

- **Why**: Workers need to be stored persistently to ensure consistent job registration and assignment, even after system failures.
- **How**: Worker data, such as availability, registration status, and assigned jobs, are stored in a relational database.

### 2. Job Status Persistence in `pitas-jobs`
The event handler in **pitas-jobs** has been extended to store job statuses and additional fields such as `serviceProvider` in the database.

- **Why**: Persisting job statuses ensures a reliable source of truth for job management, which can be used for monitoring, auditing, or future processing.
- **How**: Job status updates, such as "Job Started" or "Job Completed", are persisted when events are emitted by **pitas-workers**.

## Consequences

### Positive Consequences:
- **Increased Reliability**: Persisting worker data and job statuses makes the system more resilient to restarts or failures.
  
### Negative Consequences:
- **Performance Overhead**: Introducing persistent storage may increase system resource usage, which will need to be optimized as the system scales.