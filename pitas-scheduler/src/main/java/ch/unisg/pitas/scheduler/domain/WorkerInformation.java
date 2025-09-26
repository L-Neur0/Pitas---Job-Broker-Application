package ch.unisg.pitas.scheduler.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.UUID;


public class WorkerInformation {
    public enum Status {
        OPEN,
        OCCUPIED;

        @JsonCreator
        public static Status fromString(String value) {
            return Status.valueOf(value.toUpperCase());
        }
    }

    @Getter
    private final WorkerId workerId;

    @Getter
    private final WorkerType workerType;

    @Getter
    @Setter
    private WorkerStatus workerStatus;

    @Getter
    private final WorkerLocation workerLocation;

    @JsonCreator
    public WorkerInformation(
            @JsonProperty("workerId") WorkerId workerId,
            @JsonProperty("workerType") WorkerType workerType,
            @JsonProperty("workerStatus") WorkerStatus workerStatus,
            @JsonProperty("workerLocation") WorkerLocation workerLocation
    ) {
        this.workerId = workerId;
        this.workerType = workerType;
        this.workerStatus = workerStatus;
        this.workerLocation = workerLocation;
    }

    @Value
    public static class WorkerId {
        String value;

        @JsonCreator
        public WorkerId(@JsonProperty("value") String value) {
            this.value = value;
        }
    }


    @Value
    public static class WorkerType {
        String value;

        @JsonCreator
        public WorkerType(@JsonProperty("value") String value) {
            this.value = value;
        }
    }

    @Value
    public static class WorkerStatus {
        Status value;

        @JsonCreator
        public WorkerStatus(@JsonProperty("value") Status value) {
            this.value = value;
        }
    }

    @Value
    public static class WorkerLocation {
        String value;

        @JsonCreator
        public WorkerLocation(@JsonProperty("value") String value) {
            this.value = value;
        }
    }

}

