package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;

public class NewJobAddedEvent {
    public Job.JobId jobId;
    public JobList.JobListName jobListName;

    public NewJobAddedEvent(Job.JobId jobId, JobList.JobListName jobListName) {
        this.jobId = jobId;
        this.jobListName = jobListName;
    }
}

