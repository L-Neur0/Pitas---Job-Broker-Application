package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.WorkerInformation;
import java.util.List;

public interface GetWorkerInformationsPort {
    WorkerInformation getWorkerInformations(WorkerInformation.WorkerType type);
}
