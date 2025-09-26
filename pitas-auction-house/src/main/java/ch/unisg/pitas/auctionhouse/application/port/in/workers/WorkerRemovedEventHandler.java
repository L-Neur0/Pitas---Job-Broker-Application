package ch.unisg.pitas.auctionhouse.application.port.in.workers;

public interface WorkerRemovedEventHandler {

    boolean handleWorkerRemovedEvent(WorkerRemovedEvent workerRemovedEvent);
}
