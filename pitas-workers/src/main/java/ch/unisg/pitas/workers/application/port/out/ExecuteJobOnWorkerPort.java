package ch.unisg.pitas.workers.application.port.out;

import ch.unisg.pitas.workers.domain.JobExecutionData;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.Worker.WorkerId;

public interface ExecuteJobOnWorkerPort {
    JobExecutionData.OutputData executeJob(Worker.WorkerLocation workerLocation, JobExecutionData.JobId jobId, JobExecutionData.InputData inputData, String resultCallbackUrl);
}
