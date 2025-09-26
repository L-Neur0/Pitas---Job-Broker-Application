package ch.unisg.pitas.workers.application.port.out;

import ch.unisg.pitas.workers.domain.Worker;

public interface UpdateWorkerPort {
    void updateWorker(Worker worker);
}
