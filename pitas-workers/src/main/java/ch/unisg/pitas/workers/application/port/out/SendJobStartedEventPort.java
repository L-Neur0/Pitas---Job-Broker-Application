package ch.unisg.pitas.workers.application.port.out;

import ch.unisg.pitas.workers.domain.JobExecutionData;

public interface SendJobStartedEventPort {
    void sendJobStartedEvent(JobExecutionData.JobId jobId);
}
