package ch.unisg.pitas.worker.calculator.domain;

import lombok.Data;

@Data
public class RegisterWorkerRequestDTO {
    private String type;
    private String location;
}