package ch.unisg.pitas.workers.adapter.in.formats;

import lombok.Data;

@Data

public class ExecuteJobOnWorkerRequestDTO {
    private String jobId;
    private String input;
    private String callbackUrl;
}
