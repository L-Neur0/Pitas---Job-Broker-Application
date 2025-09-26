# 10. Interservice Data Access for Job Scheduling in PITAS

Date: 2024-10-09

## Status  
Accepted

## Context  
The **pitas-scheduler** requires information from both the **pitas-jobs** and **pitas-workers** services to assign jobs to workers. 
When a new job is added to **pitas-jobs**, the scheduler must retrieve detailed job data and find an available worker capable of performing the job. 
To achieve this, interservice communication is required.

## Decision  
We have chosen to use the **Data Access Interservice Communication Pattern**. 
This pattern allows the **pitas-scheduler** to fetch the necessary information from external services when needed, ensuring that it remains stateless and only coordinates job assignments based on real-time data from **pitas-jobs** and **pitas-workers**.

### Workflow
1. When a job is added to **pitas-jobs**, it triggers a call to the **pitas-scheduler** with the job ID.
2. The **pitas-scheduler** uses the job ID to fetch detailed job information from **pitas-jobs** via the `getJobInformationPort`.
3. Based on the job type, the **pitas-scheduler** queries **pitas-workers** for a list of workers compatible with the job type, using the `getWorkerInformationsPort`.
4. The **pitas-scheduler** checks the list of workers, selects an available worker, and sends a "Job Assigned" event to **pitas-jobs**, updating the `serviceProvider` field with the worker's ID, prefixed by "internal-worker." (Using `sendJobAssignedEventPort`).
5. Finally, the **pitas-scheduler** instructs **pitas-workers** to execute the job by sending the worker ID, job ID, and the input data required for the job. (Using `executeWorkerPort`).

### Alternatives Considered
- **Direct Database Access**: Allowing **pitas-scheduler** to directly access the job and worker databases was considered but rejected to avoid tight coupling and to maintain service boundaries.
- **In-Memory Job and Worker Data**: Storing job and worker data within **pitas-scheduler** was also considered but would reduce flexibility, especially in a distributed system.

## Consequences

### Positive Consequences
- **Simplicity**: The **pitas-scheduler** remains stateless, making it easier to manage and scale. It only handles job scheduling by accessing necessary data from other services.
- **Modularity**: By keeping **pitas-jobs**, **pitas-workers**, and **pitas-scheduler** decoupled, changes in one service won’t affect the others, leading to easier maintenance.

### Negative Consequences
- **Latency**: Interservice communication introduces potential network delays, which could impact the speed of job scheduling.
- **Service Dependency**: The **pitas-scheduler** depends on the availability and responsiveness of **pitas-jobs** and **pitas-workers** to function correctly.

