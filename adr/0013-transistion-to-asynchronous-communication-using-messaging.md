# 13. Transistion to Asynchronous Communication using Messaging
**Date**: 2024-10-19

## Status  
Accepted

## Context  
The PITAS system currently uses **synchronous communication** between services, such as `pitas-jobs`, `pitas-scheduler`, and `pitas-workers`. This synchronous approach ensures real-time job state updates but introduces tight coupling between services. As the system grows, this synchronous model increases the risk of cascading failures and limits scalability. To enhance resilience and flexibility, we need to transition to an **asynchronous communication** model using a messaging system.

## Decision  
We will transition to **asynchronous communication** using a messaging system, where services will emit and subscribe to events (e.g., **JobAssigned**, **JobCompleted**) instead of relying on direct synchronous API calls. This will decouple services and improve fault tolerance.

### Why Asynchronous Communication?
- **Resilience**: Services can function independently, even if another service is temporarily unavailable. This reduces the risk of cascading failures.
- **Scalability**: Asynchronous messaging allows services to process events at their own pace, improving the system's ability to handle higher loads.
- **Loose Coupling**: By decoupling services, it becomes easier to add or modify services without disrupting others.
- **Fault Tolerance**: Messaging systems can queue events, ensuring that jobs are eventually processed, even in cases of temporary service downtime.

## Consequences  

### Positive Consequences:
- **Improved System Resilience**: Services can recover and continue processing independently if another service fails or is slow to respond.
- **Enhanced Scalability**: The system will be better equipped to scale as load increases, with services handling events in parallel.
- **Flexibility in Service Updates**: Service updates or additions can be done with minimal risk of breaking other services due to loose coupling.

### Negative Consequences:
- **Increased Complexity**: Introducing messaging adds infrastructure complexity (e.g., message brokers), which requires additional monitoring and management.
- **Eventual Consistency**: With asynchronous communication, services may not have immediate consistency, and updates may take time to propagate across the system.