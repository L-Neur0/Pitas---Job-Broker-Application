package ch.unisg.pitas.workers.adapter.out.persistence.mongodb;

import ch.unisg.pitas.workers.application.port.out.LoadWorkerPort;
import ch.unisg.pitas.workers.application.port.out.UpdateWorkerPort;
import ch.unisg.pitas.workers.application.port.out.AddWorkerPort;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WorkerPersistenceAdapter implements
        AddWorkerPort,
        UpdateWorkerPort,
        LoadWorkerPort {

    @Autowired
    private final WorkerRepository workerRepository;

    private final WorkerMapper workerMapper;

    @Override
    public void addWorker(Worker worker) {
        MongoWorkerDocument mongoWorkerDocument = workerMapper.mapToMongoDocument(worker);
        workerRepository.insert(mongoWorkerDocument);
    }

    @Override
    public void updateWorker(Worker worker) {
        MongoWorkerDocument mongoJobDocument = workerMapper.mapToMongoDocument(worker);
        workerRepository.insert(mongoJobDocument);
    }

    @Override
    public Worker loadWorker(Worker.WorkerId workerId, WorkerPool.WorkerPoolName workerPoolName) throws WorkerNotFoundError {
        MongoWorkerDocument mongoWorkerDocument = workerRepository.findByWorkerId(workerId.getValue(),workerPoolName.getValue());
        if (mongoWorkerDocument == null) {
            throw new WorkerNotFoundError();
        }
        Worker worker = workerMapper.mapToDomainEntity(mongoWorkerDocument);
        return worker;
    }



    // Before it was a list
@Override
public Worker loadWorkesByType(Worker.WorkerType workerType, WorkerPool.WorkerPoolName workerPoolName) throws WorkerNotFoundError {
    MongoWorkerDocument mongoWorkerDocument = workerRepository.findByWorkerType(workerType.getValue(), workerPoolName.getValue())
            .stream()
            .findFirst()
            .orElseThrow(WorkerNotFoundError::new);
    return workerMapper.mapToDomainEntity(mongoWorkerDocument);
}

}

