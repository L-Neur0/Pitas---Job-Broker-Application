package ch.unisg.pitas.workers.application.port.out;

import ch.unisg.pitas.workers.domain.JobExecutionData;

public interface SendJobFinishedEventPort {
    void sendJobFinishedEvent(JobExecutionData.JobId jobId, JobExecutionData.OutputData outputData);
}
