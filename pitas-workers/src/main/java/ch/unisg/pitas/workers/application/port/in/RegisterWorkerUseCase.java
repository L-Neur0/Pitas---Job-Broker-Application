package ch.unisg.pitas.workers.application.port.in;

import ch.unisg.pitas.workers.domain.WorkerPool;

public interface RegisterWorkerUseCase {
    void registerWorker(WorkerPool workerPool, RegisterWorkerCommand command);
}