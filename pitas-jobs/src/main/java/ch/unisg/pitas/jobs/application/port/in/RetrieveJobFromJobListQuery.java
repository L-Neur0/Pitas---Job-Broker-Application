package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job.JobId;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

@Value
public class RetrieveJobFromJobListQuery extends SelfValidating<RetrieveJobFromJobListQuery> {

    @NotNull
    private final JobId jobId;

    public RetrieveJobFromJobListQuery(JobId jobId) {
        this.jobId = jobId;
        this.validateSelf();
    }
}
