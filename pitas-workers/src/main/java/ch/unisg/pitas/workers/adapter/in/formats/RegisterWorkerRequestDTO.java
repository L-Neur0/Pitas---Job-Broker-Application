package ch.unisg.pitas.workers.adapter.in.formats;

import lombok.Data;

@Data
public class RegisterWorkerRequestDTO {
    private String type;
    private String location;
}