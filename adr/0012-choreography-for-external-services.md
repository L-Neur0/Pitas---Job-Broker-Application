# 12. Introduction of Choreography for External Services in PITAS

Date: 2024-10-19

## Status  
Accepted

## Context  
The PITAS system is currently using **orchestration** for job scheduling and worker management, where the `pitas-scheduler` coordinates job assignments internally between services like `pitas-jobs` and `pitas-workers`. However, as external services such as auction house systems are planned to be integrated, it is necessary to introduce a **choreography model** to allow these external services to react to job events autonomously without relying on a central orchestrator.

Introducing choreography will enable external services to subscribe to events and act based on them without requiring direct interaction or coordination from the internal PITAS system.

## Decision  
We have decided to introduce a **choreography model** for coordinating with external services in the PITAS system. This model will allow external services to react to job-related events, such as **JobAssigned** and **JobCompleted**, by subscribing to these events and handling them independently.

### Workflow
1. When a job is assigned within the PITAS system, the **pitas-scheduler** emits a **JobAssigned** event.
2. External services, such as an auction service or external job providers, subscribe to the **JobAssigned** event and process it autonomously.
3. External services handle their tasks without further coordination from the PITAS system.
4. The **pitas-scheduler** continues to manage internal services (e.g., `pitas-workers`) using orchestration, but external services operate in parallel through event subscription and reaction.

### Alternatives Considered
- **Extending Orchestration to External Services**: Extending the current orchestration model to handle external services was considered but rejected to avoid increasing the complexity and dependencies on the central `pitas-scheduler`.
- **Synchronous API Calls**: Using synchronous API calls for external services was considered but would introduce tight coupling and reduce the scalability of the system as new external services are added.

## Consequences

### Positive Consequences
- **Scalability**: The choreography model allows for the easy addition of new external services without modifying the internal orchestration logic, improving system scalability.
- **Flexibility**: External services can act independently, reducing dependencies and enabling each service to operate at its own pace.

### Negative Consequences
- **Lack of Central Control**: Without a central orchestrator, external services may require additional monitoring to ensure they process events correctly.
- **Complex Event Handling**: As the number of external services increases, managing and tracking events may become more complex.

