package ch.unisg.pitas.worker.calculator.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobResult {
    private String jobId;
    private String result;
}