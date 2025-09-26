package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.application.handler.WorkerRemovedHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerRemovedEvent;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Template for receiving a worker removed event via HTTP.
 * Note: This class is only meant as a starting point. You should modify this class as you see fit!
 */
@RestController
public class WorkerRemovedEventListenerHttpAdapter {

    @DeleteMapping(path = "/workers/{workerId}")
    public ResponseEntity<Void> handleWorkerRemovedEvent(@PathVariable("workerId") String workerId) {
        WorkerRemovedEvent workerRemovedEvent = new WorkerRemovedEvent(
            new WorkerRegistry.WorkerIdentifier(workerId)
        );

        WorkerRemovedHandler workerRemovedHandler = new WorkerRemovedHandler();
        workerRemovedHandler.handleWorkerRemovedEvent(workerRemovedEvent);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
