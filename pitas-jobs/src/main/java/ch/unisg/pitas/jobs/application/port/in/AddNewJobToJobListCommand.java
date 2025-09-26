package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job;
import lombok.Getter;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

@Value
public class AddNewJobToJobListCommand extends SelfValidating<AddNewJobToJobListCommand> {

    @NotNull
    private final Job.JobName jobName;

    @Getter
    private final Job.OriginalJobUri originalJobUri;

    @NotNull
    private final Job.JobType jobType;

    @Getter
    private final Job.InputData jobInput;

    @Getter
    private final Job.MaxCredits jobMaxCredits;

    public AddNewJobToJobListCommand(Job.JobName jobName, Job.OriginalJobUri originalJobUri,
                                     Job.JobType jobType, Job.MaxCredits maxCredits, Job.InputData input) {
        this.jobName = jobName;
        this.originalJobUri = originalJobUri;
        this.jobType = jobType;
        this.jobInput = input;
        this.jobMaxCredits = maxCredits;

        this.validateSelf();
    }
}
