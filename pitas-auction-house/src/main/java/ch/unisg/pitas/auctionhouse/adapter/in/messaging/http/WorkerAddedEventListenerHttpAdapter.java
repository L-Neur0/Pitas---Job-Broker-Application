package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.application.handler.WorkerAddedHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEvent;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
// * Template for receiving a worker added event via HTTP.
 * Note: This class is only meant as a starting point. You should modify this class as you see fit!
 */
@Profile("http-websub")
@RestController
public class WorkerAddedEventListenerHttpAdapter {

    @PostMapping(path = "/workers/{jobType}/{workerId}")
    public ResponseEntity<Void> handleWorkerAddedEvent(@PathVariable("jobType") String jobType,
            @PathVariable("workerId") String workerId) {
        System.out.println("Received worker HTTP"+ workerId +" added event for job type " + jobType );

        WorkerAddedEvent workerAddedEvent = new WorkerAddedEvent(
            new WorkerRegistry.WorkerIdentifier(workerId),
            new Auction.AuctionedJobType(jobType)
        );

        WorkerAddedHandler newWorkerHandler = new WorkerAddedHandler();
        newWorkerHandler.handleNewWorkerEvent(workerAddedEvent);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
