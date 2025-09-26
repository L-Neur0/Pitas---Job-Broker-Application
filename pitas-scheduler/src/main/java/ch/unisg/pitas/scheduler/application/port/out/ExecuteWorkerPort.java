// File: pitas-scheduler/src/main/java/ch/unisg/pitas/scheduler/application/port/out/ExecuteWorkerPort.java
package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.JobInformation;
import ch.unisg.pitas.scheduler.domain.WorkerInformation;

public interface ExecuteWorkerPort {
    void executeWorker(WorkerInformation.WorkerId workerId, JobInformation.JobId jobId, JobInformation.InputData inputData, JobInformation.OriginalJobUri callbackUrl);
}