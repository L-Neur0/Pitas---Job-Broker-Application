package ch.unisg.pitas.workers.application.service;

import ch.unisg.pitas.workers.application.port.in.RegisterWorkerCommand;
import ch.unisg.pitas.workers.application.port.in.RegisterWorkerUseCase;
import ch.unisg.pitas.workers.application.port.out.AddWorkerPort;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service("RegisterWorker")
@RequiredArgsConstructor
public class RegisterWorkerService implements RegisterWorkerUseCase {

    private final AddWorkerPort addWorkerToRepositoryPort;
    @Value("${pitas.auction-house-baseuri}")
    private String AuctionHouseUrl;

    @Override
    public void registerWorker(WorkerPool workerPool, RegisterWorkerCommand command) {
        Worker worker = workerPool.addNewWorkerWithTypeAndLocation(command.getWorkerType(), command.getWorkerLocation());
        // Register in workerPool
        addWorkerToRepositoryPort.addWorker(worker);

        // Here I notify the auction house to add the wroker to the worker registry
        System.out.println("Sending request to auction house to register in the worker registry" + worker.getWorkerType().getValue());
        notifyAuctionHouse(worker.getWorkerType().getValue(), worker.getWorkerId().getValue());
    }

    private void notifyAuctionHouse(String workerType, String workerId) {
        RestTemplate restTemplate = new RestTemplate();

        String auctionHouseNotificationUrl = String.format("%s/workers/%s/%s", AuctionHouseUrl, workerType, workerId);

        try {
            restTemplate.postForEntity(auctionHouseNotificationUrl, null, Void.class);
            System.out.println("Worker successfully notified to the auction house.");
        } catch (Exception e) {
            System.err.println("Error notifying auction house: " + e.getMessage());
        }
    }
}
