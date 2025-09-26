package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.scheduler.domain.NoWorkerAvailableError;
import ch.unisg.pitas.scheduler.domain.Scheduler;

public interface AssignJobToWorkerUseCase {
    void assignJobToWorker(Scheduler scheduler, AssignJobToWorkerCommand command) throws NoWorkerAvailableError;
}

