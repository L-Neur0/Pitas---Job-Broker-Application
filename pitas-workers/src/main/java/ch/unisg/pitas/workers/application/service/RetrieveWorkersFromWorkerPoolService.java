package ch.unisg.pitas.workers.application.service;

import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolQuery;
import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolUseCase;
import ch.unisg.pitas.workers.application.port.out.LoadWorkerPort;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service("RetrieveJobFromJobList")
public class RetrieveWorkersFromWorkerPoolService implements RetrieveWorkersFromWorkerPoolUseCase {

    private final LoadWorkerPort loadWorkerFromRepositoryPort;  // Port to access the repository

    @Override
    public Worker retrieveWorkersFromWorkerList(WorkerPool workerPool, RetrieveWorkersFromWorkerPoolQuery query) throws WorkerNotFoundError {
        try {
            // Try to retrieve workers from the memory
            return workerPool.retrieveWorkersByType(query.getWorkerType());
        } catch (WorkerNotFoundError e) {
            return loadWorkerFromRepositoryPort.loadWorkesByType(query.getWorkerType(), workerPool.getWorkerPoolName());
        }
    }
}