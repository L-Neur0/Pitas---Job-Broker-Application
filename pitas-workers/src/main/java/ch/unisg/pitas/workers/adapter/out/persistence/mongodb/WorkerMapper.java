package ch.unisg.pitas.workers.adapter.out.persistence.mongodb;

import ch.unisg.pitas.workers.domain.WorkerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ch.unisg.pitas.workers.domain.Worker;

@Component
 public class WorkerMapper {

    @Autowired
    private WorkerPool workerPool;

    Worker mapToDomainEntity(MongoWorkerDocument worker) {
        return new Worker(
                new Worker.WorkerId(worker.workerId),
                new Worker.WorkerType(worker.workerType),
                new Worker.WorkerStatus(Worker.Status.valueOf(worker.workerStatus)),
                new Worker.WorkerLocation(worker.workerLocation)
        );
    }

    MongoWorkerDocument mapToMongoDocument(Worker worker) {

        String workerId =
                (worker.getWorkerId() == null) ? ""
                        : worker.getWorkerId().getValue();

        String workerType =
                (worker.getWorkerType() == null) ? ""
                        : worker.getWorkerType().getValue();

        String workerStatus =
                (worker.getWorkerStatus() == null) ? ""
                        : String.valueOf(worker.getWorkerStatus().getValue());

        String workerLocation =
                (worker.getWorkerLocation() == null) ? ""
                        : worker.getWorkerLocation().getValue();



        return new MongoWorkerDocument(
                workerId,
                workerType,
                workerStatus,
                workerLocation,
                workerPool.getWorkerPoolName().getValue()
        );
    }
}
