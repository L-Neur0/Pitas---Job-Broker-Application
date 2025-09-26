package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.JobInformation;
import ch.unisg.pitas.scheduler.domain.WorkerInformation;

public interface SendJobAssignedEventPort {
    void sendJobAssignedEvent(JobInformation.JobId jobId, WorkerInformation.WorkerId workerId);
}
