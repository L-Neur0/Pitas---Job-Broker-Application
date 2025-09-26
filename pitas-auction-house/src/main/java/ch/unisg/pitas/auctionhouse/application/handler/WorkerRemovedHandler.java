package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import org.springframework.stereotype.Component;

/**
 * Handler for worker removed events. It removes the worker from this auction house's worker
 * registry.
 */
@Component
public class WorkerRemovedHandler implements WorkerRemovedEventHandler {

    @Override
    public boolean handleWorkerRemovedEvent(WorkerRemovedEvent workerRemovedEvent) {
        return WorkerRegistry.getInstance().removeWorker(workerRemovedEvent.getWorkerId());
    }
}
