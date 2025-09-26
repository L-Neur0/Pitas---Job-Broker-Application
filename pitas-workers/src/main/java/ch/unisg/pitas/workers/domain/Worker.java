// File: pitas-workers/src/main/java/ch/unisg/pitas/workers/domain/Worker.java
package ch.unisg.pitas.workers.domain;

import ch.unisg.pitas.workers.application.port.out.ExecuteJobOnWorkerPort;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.UUID;

public class Worker {

    public enum Status {
        OPEN, OCCUPIED
    }

    @Getter
    private final WorkerId workerId;

    @Getter
    private final WorkerType workerType;

    @Getter
    private final WorkerLocation workerLocation;

    @Getter @Setter
    private WorkerStatus workerStatus;

    public Worker(WorkerType workerType, WorkerLocation workerLocation) {
        this.workerId = new WorkerId(UUID.randomUUID().toString());
        this.workerType = workerType;
        this.workerStatus = new WorkerStatus(Status.OPEN);
        this.workerLocation = workerLocation;
    }

    //Constructor from repo
    public Worker(WorkerId workerId, WorkerType workerType, WorkerStatus workerStatus, WorkerLocation workerLocation) {
        this.workerId = workerId;
        this.workerType = workerType;
        this.workerStatus = workerStatus;
        this.workerLocation = workerLocation;
    }

    @Value
    public static class WorkerId {
        String value;
    }

    @Value
    public static class WorkerType {
        String value;
    }

    @Value
    public static class WorkerStatus {
        Status value;
    }

    @Value
    public static class WorkerLocation {
        String value;
    }
}