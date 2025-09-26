package ch.unisg.pitas.workers.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WorkerPoolTest {

    private WorkerPool workerPool;

    @BeforeEach
    public void setUp() {
        workerPool = new WorkerPool();
    }

    @Test
    public void testAddAndRetrieveWorker() {
        Worker addedWorker = workerPool.addNewWorkerWithTypeAndLocation(new Worker.WorkerType("calculator"), new Worker.WorkerLocation("http://localhost:8085/"));

        Worker retrievedWorker = null;
        try {
            retrievedWorker = workerPool.retrieveWorkerById(addedWorker.getWorkerId());
        } catch (WorkerNotFoundError e) {
            throw new RuntimeException(e);
        }
        assertEquals(addedWorker.getWorkerId(), retrievedWorker.getWorkerId());
    }

    @Test
    public void testWorkerNotFound() {
        assertThrows(WorkerNotFoundError.class, () -> {
            workerPool.retrieveWorkerById(new Worker.WorkerId("nonexistent"));
        });
    }
}