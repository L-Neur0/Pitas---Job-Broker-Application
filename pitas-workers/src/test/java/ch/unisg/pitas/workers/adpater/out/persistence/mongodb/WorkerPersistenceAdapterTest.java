//package ch.unisg.pitas.workers.adpater.out.persistence.mongodb;
//
//import ch.unisg.pitas.workers.adapter.out.persistence.mongodb.MongoWorkerDocument;
//import ch.unisg.pitas.workers.adapter.out.persistence.mongodb.WorkerMapper;
//import ch.unisg.pitas.workers.adapter.out.persistence.mongodb.WorkerPersistenceAdapter;
//import ch.unisg.pitas.workers.adapter.out.persistence.mongodb.WorkerRepository;
//import ch.unisg.pitas.workers.application.port.out.ExecuteJobOnWorkerPort;
//import ch.unisg.pitas.workers.domain.Worker;
//import ch.unisg.pitas.workers.domain.WorkerPool;
//import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.context.annotation.Import;
//
//import java.util.List;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
//@AutoConfigureDataMongo
//@Import({WorkerPersistenceAdapter.class, WorkerMapper.class})
//public class WorkerPersistenceAdapterTest {
//
//    @Autowired
//    private WorkerRepository workerRepository;
//
//    @Autowired
//    private WorkerPersistenceAdapter adapterUnderTest;
//
//    @Test
//    void addsNewWorker() {
//        String testWorkerId = UUID.randomUUID().toString();
//        String testWorkerType = "calculator";
//        String testWorkerLocation = "http://localhost:8085/";
//        String testWorkerPoolName = "pitas-workers-tutors";
//
//        Worker testWorker = new Worker(
//                new Worker.WorkerId(testWorkerId),
//                new Worker.WorkerType(testWorkerType),
//                new Worker.WorkerStatus(Worker.Status.OPEN),
//                new Worker.WorkerLocation(testWorkerLocation)
//        );
//
//        adapterUnderTest.addWorker(testWorker);
//
//        MongoWorkerDocument retrievedDoc = workerRepository.findByWorkerId(testWorkerId, testWorkerPoolName);
//        assertThat(retrievedDoc.getWorkerId()).isEqualTo(testWorkerId);
//        assertThat(retrievedDoc.getWorkerType()).isEqualTo(testWorkerType);
//        assertThat(retrievedDoc.getWorkerLocation()).isEqualTo(testWorkerLocation);
//        assertThat(retrievedDoc.getWorkerPoolName()).isEqualTo(testWorkerPoolName);
//    }
//
//    @Test
//    void retrievesWorker() throws WorkerNotFoundError {
//        String testWorkerId = UUID.randomUUID().toString();
//        String testWorkerType = "calculator";
//        String testWorkerStatus = "OPEN";
//        String testWorkerLocation = "http://localhost:8085/";
//        String testWorkerPoolName = "pitas-workers-tutors";
//
//        MongoWorkerDocument mongoWorker = new MongoWorkerDocument(
//                testWorkerId, testWorkerType, testWorkerStatus, testWorkerLocation, testWorkerPoolName
//        );
//        workerRepository.insert(mongoWorker);
//
//        Worker retrievedWorker = adapterUnderTest.loadWorker(
//                new Worker.WorkerId(testWorkerId),
//                new WorkerPool.WorkerPoolName(testWorkerPoolName)
//        );
//
//        assertThat(retrievedWorker.getWorkerId().getValue()).isEqualTo(testWorkerId);
//        assertThat(retrievedWorker.getWorkerType().getValue()).isEqualTo(testWorkerType);
//        assertThat(retrievedWorker.getWorkerLocation().getValue()).isEqualTo(testWorkerLocation);
//    }
//
//    @Test
//    void retrievesWorkerThrowsNotFoundError() {
//        String nonExistentWorkerId = UUID.randomUUID().toString();
//        String testWorkerPoolName = "pitas-workers-tutors";
//
//        assertThrows(WorkerNotFoundError.class, () -> {
//            adapterUnderTest.loadWorker(new Worker.WorkerId(nonExistentWorkerId), new WorkerPool.WorkerPoolName(testWorkerPoolName));
//        });
//    }
//
//    @Test
//    void retrievesWorkersByType() throws WorkerNotFoundError {
//        String testWorkerType = "calculator";
//        String testWorkerStatus = "OPEN";
//        String testWorkerPoolName = "pitas-workers-tutors";
//
//        String workerId1 = UUID.randomUUID().toString();
//        String workerId2 = UUID.randomUUID().toString();
//
//        MongoWorkerDocument worker1 = new MongoWorkerDocument(workerId1, testWorkerType, testWorkerStatus, "http://localhost:8085/", testWorkerPoolName);
//        MongoWorkerDocument worker2 = new MongoWorkerDocument(workerId2, testWorkerType, testWorkerStatus, "http://localhost:8086/", testWorkerPoolName);
//
//        workerRepository.insert(worker1);
//        workerRepository.insert(worker2);
//
//        List<Worker> retrievedWorkers = adapterUnderTest.loadWorkesByType(
//                new Worker.WorkerType(testWorkerType), new WorkerPool.WorkerPoolName(testWorkerPoolName)
//        );
//
//        assertThat(retrievedWorkers).hasSizeGreaterThanOrEqualTo(2);
//
//        assertThat(retrievedWorkers.stream().map(worker -> worker.getWorkerId().getValue()))
//                .contains(workerId1, workerId2);
//    }
//}
