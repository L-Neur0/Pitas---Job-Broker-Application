package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.scheduler.domain.JobInformation;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class AssignJobToWorkerCommand extends SelfValidating<AssignJobToWorkerCommand> {
    @NotNull
    private final JobInformation.JobId jobId;

    public AssignJobToWorkerCommand(JobInformation.JobId jobId) {
        this.jobId = jobId;
        this.validateSelf();
    }
}
