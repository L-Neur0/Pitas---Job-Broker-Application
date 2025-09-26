package ch.unisg.pitas.jobs.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.jobs.domain.Job.*;
import lombok.Getter;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

@Value
public class JobExecutedEvent extends SelfValidating<JobExecutedEvent> {

    @NotNull
    private final JobId jobId;

    @Getter
    private final ServiceProvider serviceProvider;

    @Getter
    private final OutputData outputData;

    public JobExecutedEvent(JobId jobId, ServiceProvider serviceProvider, OutputData outputData) {
        this.jobId = jobId;
        this.serviceProvider = serviceProvider;
        this.outputData = outputData;

        this.validateSelf();
    }



}
