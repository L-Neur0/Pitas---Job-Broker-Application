package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import org.springframework.stereotype.Component;

@Component
public class WorkerAddedHandler implements WorkerAddedEventHandler {

    @Override
    public boolean handleNewWorkerEvent(WorkerAddedEvent workerAddedEvent) {
        return WorkerRegistry.getInstance().addWorker(workerAddedEvent.getJobType(),
            workerAddedEvent.getWorkerId());
    }
}
