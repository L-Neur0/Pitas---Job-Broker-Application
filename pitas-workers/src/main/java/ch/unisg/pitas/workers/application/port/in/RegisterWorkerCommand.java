package ch.unisg.pitas.workers.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workers.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class RegisterWorkerCommand extends SelfValidating<RegisterWorkerCommand> {

    @NotNull
    private final Worker.WorkerType workerType;

    @NotNull
    private final Worker.WorkerLocation workerLocation;

    public RegisterWorkerCommand(Worker.WorkerType workerType, Worker.WorkerLocation workerLocation) {
        this.workerType = workerType;
        this.workerLocation = workerLocation;
        this.validateSelf();
    }
}