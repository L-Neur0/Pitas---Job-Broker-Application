package ch.unisg.pitas.workers.adapter.out.formats;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobResultDTO {
    private String jobId;
    private String result;
}
