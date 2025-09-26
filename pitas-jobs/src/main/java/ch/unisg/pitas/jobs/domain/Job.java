package ch.unisg.pitas.jobs.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.net.URI;
import java.util.UUID;

/**This is a domain entity**/
public class Job {
    public enum Status {
        OPEN, ASSIGNED, RUNNING, EXECUTED
    }

    @Getter
    private final JobId jobId;

    @Getter
    private final JobName jobName;

    @Getter
    private final JobType jobType;

    @Getter
    private MaxCredits maxCredits;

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


    public Job(JobName jobName, JobType jobType, MaxCredits maxCredits, InputData input) {
        this.jobId = new JobId(UUID.randomUUID().toString());
        this.jobName = jobName;
        this.jobType = jobType;
        this.inputData = input;
        this.maxCredits = maxCredits;
        this.jobStatus = new JobStatus(Status.OPEN);
    }

    //Constructor from repo
    public Job(JobId jobId, JobName jobName, OriginalJobUri originalJobUri, JobType jobType,
               InputData input, OutputData output, JobStatus jobStatus, ServiceProvider serviceProvider, MaxCredits maxCredits) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.originalJobUri = originalJobUri;
        this.jobType = jobType;
        this.inputData = input;
        this.outputData = output;
        this.jobStatus = jobStatus;
        this.serviceProvider = serviceProvider;
        this.maxCredits = maxCredits;
    }

    public static Job createJobWithNameAndTypeAndMaxCredits(JobName name, JobType type, MaxCredits maxCredits) {
        //This is a simple debug message to see that the request has reached the right method in the core
        System.out.println("New Job: " + name.getValue() + " " + type.getValue());
        return new Job(name, type, maxCredits, null);
    }

    public static Job createJobWithNameAndTypeAndMaxCreditsAndInput(JobName name, JobType type, MaxCredits maxCredits, InputData input) {
        //This is a simple debug message to see that the request has reached the right method in the core
        System.out.println("New Job: " + name.getValue() + " " + type.getValue());
        return new Job(name, type, maxCredits, input);
    }

    //This is for recreating a job from a repository.
    public static Job createwithIdNameUriTypeInputOutputStatusProviderMaxCredits(JobId jobId,
                                                                                 JobName jobName, OriginalJobUri jobUri, JobType jobType, InputData input,
                                                                                 OutputData output, JobStatus jobStatus, ServiceProvider provider, MaxCredits maxCredits) {
        return new Job(jobId, jobName, jobUri, jobType, input, output, jobStatus, provider, maxCredits);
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
    public static class JobStatus {
        Status value;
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

