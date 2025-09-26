package ch.unisg.pitas.scheduler.adapter.out.formatter;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExecuteJobOnWorkerRequestDTO {
    private String jobId;
    private String input;
    private String callbackUrl;
}
