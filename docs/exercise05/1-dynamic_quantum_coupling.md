# Dynamic Quantum Coupling in the PITAS System  
**Group 4**  
**October 19, 2024**

## Introduction

Dynamic Quantum Coupling in the PITAS system evaluates how the architecture supports key aspects such as **Consistency**, **Communication**, and **Coordination**. The analysis focuses on how these three dimensions are handled by the microservices in the PITAS system, which manage job lifecycle events, scheduling, and worker pool management. The discussion also explores how event-driven communication and hexagonal architecture are used to manage job state transitions effectively.

## Current Implementation of Dynamic Quantum Coupling in the PITAS System

### 1. Consistency

Consistency is a critical factor for ensuring that job state changes, such as moving from "ASSIGNED" to "RUNNING" or "COMPLETED," are reflected accurately across different services in the system.

**Current Implementation:**  
The PITAS system employs an **event-driven architecture** to manage job state transitions. This is accomplished through the use of **domain events** that are emitted when significant job state changes occur. For instance:
- The `pitas-scheduler` service emits a **JobAssigned** event when a job is assigned to a worker.
- The `pitas-workers` service emits a **JobStarted** event when a job starts.
- A **JobCompleted** event is emitted once a job is completed.

This approach ensures that each service receives updates about job states in an **eventually consistent** manner, as there is no need for strict consistency across services. The asynchronous nature of these updates tolerates minor delays without significantly impacting the system’s performance.

### Decision: Eventual Consistency
The PITAS system continues to use **eventual consistency** to manage job state across services. The system does not require **strict consistency** since minor delays in reflecting job state changes are acceptable for its current use case.

### 2. Communication

The PITAS system currently relies on **synchronous communication** to ensure real-time interactions between services. This method requires services to wait for immediate responses from one another, ensuring that job state transitions happen in a tightly coordinated manner. However, this approach can lead to stronger coupling between services and increases the risk of cascading failures if one service is unavailable or slow to respond.

**Current Implementation:**  
Services such as `pitas-jobs`, `pitas-scheduler`, and `pitas-workers` communicate using **synchronous API calls**. When a job is assigned or completed, direct communication ensures that each service is updated in real-time. This guarantees that job state transitions are handled immediately, but it also means that services are blocked while waiting for responses, increasing dependency between them and potentially impacting system resilience.

#### Decision: Moving Toward Asynchronous Communication
While the current system uses synchronous communication, we plan to transition to **asynchronous, event-driven communication** in the future. This change will enable services to operate more independently, reducing the risk of cascading failures and allowing services to process job-related events at their own pace. By adopting an event-driven model, services can emit events like "JobAssigned" or "JobCompleted" and other services can subscribe to and react to these events without being directly dependent on one another.

#### Rationale for Asynchronous Communication:
- **Resilience and Fault Tolerance**: Asynchronous communication will allow services to continue functioning even if one service is temporarily unavailable, reducing the risk of system-wide failures.
- **Loose Coupling**: By decoupling services, asynchronous communication will improve the overall flexibility of the system and make it easier to add new services or modify existing ones without affecting other components.
- **Scalability**: Asynchronous communication will enable better scalability, as services can process events in parallel and at their own pace, making it easier to handle increased system load in the future.

### 3. Coordination

Coordination within the PITAS system involves managing the interaction between services to ensure smooth job assignments and task execution. The system uses **orchestration** to manage internal job coordination.

**Current Implementation:**  
The `pitas-scheduler` orchestrates job assignments by matching jobs with available workers. It then send a request to `pitas-workers` to act on.

### Decision: Mixed Coordination Model
The PITAS system will continue the use of **orchestration** (for internal job assignments) and for external services, such as auction services, a **choreography model** will be added in the future, where external services react to events autonomously. This approach should offer scalability and flexibility as the system grows.

## Conclusion

The current architecture of the PITAS system effectively manages **consistency**, **communication**, and **coordination** using **event-driven architecture** and a **hexagonal design**. The system’s use of eventual consistency and asynchronous communication ensures resilience, while a future mix of orchestration and choreography will surly enable flexible coordination.
