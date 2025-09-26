package ch.unisg.pitas.scheduler.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.UUID;

/**This is a domain entity**/
public class JobInformation {
    public enum JobStatus {
        OPEN, ASSIGNED, RUNNING, EXECUTED;

        @JsonCreator
        public static JobStatus fromString(String value) {
            return JobStatus.valueOf(value.toUpperCase());
        }
    }

    @Getter
    private final JobId jobId;

    @Getter
    private final JobName jobName;

    @Getter
    private final JobType jobType;

    @Getter @Setter
    private OriginalJobUri originalJobUri;

    @Getter @Setter
    private JobStatus jobStatus;

    @Getter @Setter
    private ServiceProvider serviceProvider;

    @Getter @Setter
    private InputData inputData;

    @Getter @Setter
    private OutputData outputData;

    @Getter @Setter
    private MaxCredits maxCredits;

    private JobInformation(JobName jobName, JobType jobType, InputData input) {
        this.jobId = new JobId(UUID.randomUUID().toString());
        this.jobName = jobName;
        this.jobType = jobType;
        this.inputData = input;
        this.jobStatus = JobStatus.OPEN;
    }

    //Constructor from repo
    @JsonCreator
    public JobInformation(
        @JsonProperty("jobId") JobId jobId,
        @JsonProperty("jobName") JobName jobName,
        @JsonProperty("originalJobUri") OriginalJobUri originalJobUri,
        @JsonProperty("jobType") JobType jobType,
        @JsonProperty("inputData") InputData inputData,
        @JsonProperty("outputData") OutputData outputData,
        @JsonProperty("jobStatus") JobStatus jobStatus,
        @JsonProperty("serviceProvider") ServiceProvider serviceProvider,
        @JsonProperty("maxCredits") MaxCredits maxCredits
    ) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.originalJobUri = originalJobUri;
        this.jobType = jobType;
        this.inputData = inputData;
        this.outputData = outputData;
        this.jobStatus = jobStatus;
        this.serviceProvider = serviceProvider;
        this.maxCredits = maxCredits;
    }

    @Value
    public static class JobId {
        String value;
    }

    @Value
    public static class JobName {
        String value;
    }

    @Value
    public static class JobType {
        String value;
    }

    @Value
    public static class OriginalJobUri {
        String value;
    }

    @Value
    public static class ServiceProvider {
        String value;
    }

    @Value
    public static class InputData {
        String value;
    }

    @Value
    public static class OutputData {
        String value;
    }

    @Value
    public static class MaxCredits {
        int value;
    }
}

