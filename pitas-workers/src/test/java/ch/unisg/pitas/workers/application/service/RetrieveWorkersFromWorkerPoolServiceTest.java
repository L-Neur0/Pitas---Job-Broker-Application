//package ch.unisg.pitas.workers.application.service;
//
//import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolQuery;
//import ch.unisg.pitas.workers.application.port.out.LoadWorkerPort;
//import ch.unisg.pitas.workers.domain.Worker;
//import ch.unisg.pitas.workers.domain.WorkerPool;
//import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//
//import java.util.Collections;
//import java.util.List;
//
//import static org.mockito.Mockito.*;
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class RetrieveWorkersFromWorkerPoolServiceTest {
//
//    private WorkerPool workerPool;
//    private LoadWorkerPort loadWorkerFromRepositoryPort;
//    private RetrieveWorkersFromWorkerPoolService retrieveWorkersFromWorkerPoolService;
//
//    @BeforeEach
//    public void setUp() {
//        workerPool = Mockito.mock(WorkerPool.class);
//        loadWorkerFromRepositoryPort = Mockito.mock(LoadWorkerPort.class);
//        retrieveWorkersFromWorkerPoolService = new RetrieveWorkersFromWorkerPoolService(loadWorkerFromRepositoryPort);
//    }
//
//    @Test
//    public void testRetrieveWorkers() throws WorkerNotFoundError {
//        RetrieveWorkersFromWorkerPoolQuery query = new RetrieveWorkersFromWorkerPoolQuery(new Worker.WorkerType("calculator"));
//
//        Worker worker1 = new Worker(new Worker.WorkerType("calculator"), new Worker.WorkerLocation("http://localhost:8085/"));
//        Worker worker2 = new Worker(new Worker.WorkerType("weather"), new Worker.WorkerLocation("http://localhost:8086/"));
//        List<Worker> expectedWorkers = List.of(worker1, worker2);
//
//        when(workerPool.retrieveWorkersByType(query.getWorkerType())).thenReturn(expectedWorkers);
//
//        List<Worker> retrievedWorkers = retrieveWorkersFromWorkerPoolService.retrieveWorkersFromWorkerList(workerPool, query);
//
//        verify(workerPool, times(1)).retrieveWorkersByType(query.getWorkerType());
//
//        assertThat(retrievedWorkers).hasSize(2);
//        assertThat(retrievedWorkers.get(0).getWorkerType().getValue()).isEqualTo("calculator");
//    }
//
//    @Test
//    public void testRetrieveWorkersFromDbWhenPoolIsEmpty() throws WorkerNotFoundError {
//        RetrieveWorkersFromWorkerPoolQuery query = new RetrieveWorkersFromWorkerPoolQuery(new Worker.WorkerType("calculator"));
//
//        when(workerPool.retrieveWorkersByType(query.getWorkerType())).thenThrow(new WorkerNotFoundError());
//
//        Worker workerFromDb = new Worker(new Worker.WorkerType("calculator"), new Worker.WorkerLocation("http://localhost:8085/"));
//        List<Worker> expectedWorkersFromDb = List.of(workerFromDb);
//
//        when(loadWorkerFromRepositoryPort.loadWorkesByType(query.getWorkerType(), workerPool.getWorkerPoolName())).thenReturn(expectedWorkersFromDb);
//
//        List<Worker> retrievedWorkers = retrieveWorkersFromWorkerPoolService.retrieveWorkersFromWorkerList(workerPool, query);
//
//        verify(workerPool, times(1)).retrieveWorkersByType(query.getWorkerType());
//        verify(loadWorkerFromRepositoryPort, times(1)).loadWorkesByType(query.getWorkerType(), workerPool.getWorkerPoolName());
//
//        assertThat(retrievedWorkers).hasSize(1);
//        assertThat(retrievedWorkers.get(0).getWorkerType().getValue()).isEqualTo("calculator");
//    }
//}