package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.application.handler.WorkerAddedHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.workers.WorkerAddedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Listener that handles the event of adding a worker to this PITAS application. This class is only
 * provided as an example to help you bootstrap the project.
 */
@Profile("mqtt")
@RestController
public class WorkerAddedEventListenerMqttAdapter {

    @PostMapping(path = "/workers/{jobType}/{workerId}")
    public ResponseEntity<Void> handleWorkerAddedEvent(@PathVariable("jobType") String jobType,
                                                       @PathVariable("workerId") String workerId) {
        Logger logger = LogManager.getLogger(WorkerAddedEventListenerMqttAdapter.class);
        logger.info("Received worker MQTT" + workerId + " added event for job type " + jobType);

        WorkerAddedEvent workerAddedEvent = new WorkerAddedEvent(
            new WorkerRegistry.WorkerIdentifier(workerId),
            new Auction.AuctionedJobType(jobType)
        );


        WorkerAddedHandler newWorkerHandler = new WorkerAddedHandler();
        newWorkerHandler.handleNewWorkerEvent(workerAddedEvent);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
