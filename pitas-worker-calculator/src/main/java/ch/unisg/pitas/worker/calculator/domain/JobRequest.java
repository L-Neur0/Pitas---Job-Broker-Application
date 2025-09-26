package ch.unisg.pitas.worker.calculator.domain;

import lombok.Data;

@Data
public class JobRequest {
    private String jobId;
    private String inputData;
}