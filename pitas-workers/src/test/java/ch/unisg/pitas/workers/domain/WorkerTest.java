package ch.unisg.pitas.workers.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WorkerTest {

    @Test
    public void testWorkerStatusChange() {
        Worker worker = new Worker(new Worker.WorkerType("calculator"), new Worker.WorkerLocation("https://localhost:8085/"));
        worker.setWorkerStatus(new Worker.WorkerStatus(Worker.Status.OCCUPIED));
        assertEquals(Worker.Status.OCCUPIED, worker.getWorkerStatus().getValue());

        worker.setWorkerStatus(new Worker.WorkerStatus(Worker.Status.OPEN));
        assertEquals(Worker.Status.OPEN, worker.getWorkerStatus().getValue());
    }
}
