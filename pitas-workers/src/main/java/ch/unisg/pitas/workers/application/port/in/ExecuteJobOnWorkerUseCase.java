package ch.unisg.pitas.workers.application.port.in;

import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;

public interface ExecuteJobOnWorkerUseCase {
    void executeJobOnWorker(WorkerPool workerPool, ExecuteJobOnWorkerCommand command) throws WorkerNotFoundError;
}
