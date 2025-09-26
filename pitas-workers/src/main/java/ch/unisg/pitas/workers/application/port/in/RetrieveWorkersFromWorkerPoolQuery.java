package ch.unisg.pitas.workers.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workers.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class RetrieveWorkersFromWorkerPoolQuery extends SelfValidating<RetrieveWorkersFromWorkerPoolUseCase> {

    @NotNull
    private final Worker.WorkerType workerType;

    public RetrieveWorkersFromWorkerPoolQuery(Worker.WorkerType workerType) {
        this.workerType = workerType;
        this.validateSelf();
    }
}