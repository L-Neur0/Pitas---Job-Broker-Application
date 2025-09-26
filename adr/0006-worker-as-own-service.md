# 6. Worker as Own Service

Date: 2024-10-07

## Status

Accepted

## Context

Currently, all workers are managed by a centralized pitas-workers service, which requires a restart whenever new workers are added to the worker pool. 
This setup is inflexible and limits dynamic scalability.

## Decision

Each worker will be implemented as an independent service. This decision involves the following steps:
- **Worker Service Registration**: Each worker, upon startup, will call an API endpoint on the Worker Pool service to register itself. During registration, it will provide its address (location information) where it can be reached.
- **Worker Job Assignment**: Once registered, the Worker Pool will be responsible for assigning jobs to the worker by communicating with its endpoint. The Worker Pool keeps track of available workers and sends jobs based on worker availability.
- **Independent Scaling**: Each worker will be able to operate independently, allowing the system to scale dynamically. When more workers are needed, new Worker Services can be spun up and registered with the Worker Pool, without needing to modify or restart the existing services.

## Consequences
### Positive
- Dynamic addition of workers possible
- Increased scalability and fault tolerance

### Negative
- Code needs to be changed to support the new architecture (Additional register enpoint on Worker Pool, new independent microservices for each worker)
- Infrastructure is slightly more complex due to the need for additional services and communication between services