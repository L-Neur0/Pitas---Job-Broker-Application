# Bounded Context
![bounded-context-miro.jpg](bounded-context-miro.jpg)

## Upstream Contexts
- Job List → Scheduler
  - Reason: The Job List provides jobs to the Scheduler, making Job List the upstream context. Without available jobs, the scheduler cannot perform its task of assigning jobs to workers.
- Worker Pool → Scheduler
  - Reason: The Worker List provides the pool of internal workers that the Scheduler uses to assign jobs. Therefore, the Worker Pool is upstream.
- Auction House → Scheduler
  - Reason: When no internal workers are available, the Scheduler looks for external workers through the Auction House. The Auction House becomes upstream because the Scheduler relies on the auction system to find external workers.
- Credit System → Auction House
  - Reason: The Credit System provides the currency needed for bidding in the auction. If there aren’t enough credits available, the auction cannot proceed. Thus, the Credit System is upstream of the Auction House.
- Worker Pool -> Worker 
  - Reason: The Worker Pool is upstream of the Worker because the Worker Pool provides the Worker with the job information to execute.

## Downstream Contexts:
- Scheduler → Worker Pool
  - Reason: Scheduler will ask the Worker Pool to run a Job on a chosen Worker.
- Worker -> Worker Pool
  - Reason: The Worker will inform the Worker Pool about its availability and the job it is working on.
- Auction House → Scheduler
  - Reason: The Auction House is downstream when the Scheduler requires external workers to fill jobs. Once a worker is selected in the auction, it informs the Scheduler that the jobInformation can be assigned.