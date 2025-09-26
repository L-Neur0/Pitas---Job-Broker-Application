package ch.unisg.pitas.workers.adapter.out.formats;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobRequestDTO {
    private String jobId;
    private String inputData;
}