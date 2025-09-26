package ch.unisg.pitas.workers.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

public class JobExecutionData {

    @Getter
    private final JobId jobId;

    @Getter
    private final InputData inputData;

    @Getter @Setter
    private OutputData outputData;

    @Getter @Setter
    private String callbackUrl;

    public JobExecutionData(JobId jobId, InputData inputData) {
        this.jobId = jobId;
        this.inputData = inputData;
    }
    @Value
    public static class JobId {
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
    public static class callbackUrl {
        String value;
    }
}
