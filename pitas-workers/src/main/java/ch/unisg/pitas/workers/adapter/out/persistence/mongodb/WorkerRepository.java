package ch.unisg.pitas.workers.adapter.out.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkerRepository extends MongoRepository<MongoWorkerDocument,String> {

    public MongoWorkerDocument findByWorkerId(String workerId, String workerPoolName);

    public List<MongoWorkerDocument> findByWorkerPoolName(String workerListName);

    public List<MongoWorkerDocument> findByWorkerType(String workerType, String workerPoolName);
}

