package ch.unisg.pitas.worker.robot.domain;

import lombok.Data;

@Data
public class JobRequest {
    private String jobId;
    private String inputData;
}