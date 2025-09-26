package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.out.messaging.http.ExternalAuctionHouseNotifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
Getting result from pitas workers
 */

@RestController
@RequestMapping("/result-from-worker")
public class WorkerResultController {

    private final ExternalAuctionHouseNotifier externalAuctionHouseNotifier;

    public WorkerResultController(ExternalAuctionHouseNotifier externalAuctionHouseNotifier) {
        this.externalAuctionHouseNotifier = externalAuctionHouseNotifier;
    }

    @PostMapping
    public ResponseEntity<Void> receiveResultFromWorker(@RequestBody Map<String, String> payload) {
        try {
            String resultCallback = payload.get("resultCallback");
            String outputData = payload.get("outputData");

            if (resultCallback == null || resultCallback.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }
            // Notify the external auction house
            //TODO:  return the ID and not the URL
            externalAuctionHouseNotifier.notifyExternalAuctionHouse(resultCallback, outputData);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
