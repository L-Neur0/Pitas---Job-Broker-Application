package ch.unisg.pitas.workers.application.port.out;

import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;

public interface LoadWorkerPort {
    Worker loadWorker(Worker.WorkerId workerId, WorkerPool.WorkerPoolName workerPoolName) throws WorkerNotFoundError;
    Worker loadWorkesByType(Worker.WorkerType workerType, WorkerPool.WorkerPoolName workerPoolName) throws WorkerNotFoundError;
}
