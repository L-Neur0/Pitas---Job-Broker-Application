package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.JobInformation;

public interface GetJobInformationPort {
    JobInformation getJobInformation(JobInformation.JobId jobId);
}