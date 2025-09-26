package ch.unisg.pitas.worker.weather.domain;

import lombok.Data;

@Data
public class RegisterWorkerRequestDTO {
    private String type;
    private String location;
}