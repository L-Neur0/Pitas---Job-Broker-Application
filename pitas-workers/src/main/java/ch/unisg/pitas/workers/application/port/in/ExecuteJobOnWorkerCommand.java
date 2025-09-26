package ch.unisg.pitas.workers.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workers.domain.JobExecutionData;
import ch.unisg.pitas.workers.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class ExecuteJobOnWorkerCommand extends SelfValidating<ExecuteJobOnWorkerCommand> {

    @NotNull
    private final Worker.WorkerId workerId;

    @NotNull
    private final JobExecutionData.JobId jobId;

    @NotNull
    private final JobExecutionData.InputData inputData;

    //nullable
    private final JobExecutionData.callbackUrl resultCallbackUrl;

    public ExecuteJobOnWorkerCommand(Worker.WorkerId workerId, JobExecutionData.JobId jobId, JobExecutionData.InputData inputData, JobExecutionData.callbackUrl resultCallbackUrl) {
        this.workerId = workerId;
        this.jobId = jobId;
        this.inputData = inputData;
        this.resultCallbackUrl = resultCallbackUrl;
        this.validateSelf();
    }
    public ExecuteJobOnWorkerCommand(Worker.WorkerId workerId, JobExecutionData.JobId jobId, JobExecutionData.InputData inputData) {
        this.workerId = workerId;
        this.jobId = jobId;
        this.inputData = inputData;
        this.resultCallbackUrl = null;
        this.validateSelf();
    }

}


















































