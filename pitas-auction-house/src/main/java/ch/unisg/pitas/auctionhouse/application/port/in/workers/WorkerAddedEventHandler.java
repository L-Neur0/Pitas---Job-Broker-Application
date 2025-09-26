package ch.unisg.pitas.auctionhouse.application.port.in.workers;

public interface WorkerAddedEventHandler {

    boolean handleNewWorkerEvent(WorkerAddedEvent workerAddedEvent);
}
