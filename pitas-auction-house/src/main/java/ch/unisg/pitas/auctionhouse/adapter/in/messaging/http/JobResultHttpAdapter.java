package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.out.persistence.AuctionToJobMappingRepository;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.CompleteJobCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.CompleteJobUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller that handles HTTP requests for receiving job results from external auction houses base on the uniform API.
 * This controller implements the
 * {@link CompleteJobUseCase} use case using the {@link CompleteJobCommand}.
 */

@RestController
@RequestMapping("/auctions")
public class JobResultHttpAdapter {

    private final CompleteJobUseCase completeJobUseCase;

    private final AuctionToJobMappingRepository mappingRepository;


    public JobResultHttpAdapter(CompleteJobUseCase completeJobUseCase, AuctionToJobMappingRepository mappingRepository) {
        this.completeJobUseCase = completeJobUseCase;
        this.mappingRepository = mappingRepository;
    }

    @PostMapping("/{auctionId}/result")
    public ResponseEntity<Void> receiveJobResult(
        @PathVariable("auctionId") String auctionId,
        @RequestBody Map<String, String> payload
    ) {
        try {
            System.out.println("Succesfully received job result for auctionId: " + auctionId);
            // Validate the payload
            String outputData = payload.get("outputData");
            if (outputData == null || outputData.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Get JobId from database
            String jobId = mappingRepository.getJobId(auctionId);

            if (jobId == null) {
                throw new IllegalArgumentException("JobId not found for auctionId: " + auctionId);
            }
            // Forward to application core
            CompleteJobCommand command = new CompleteJobCommand(jobId, outputData);
            completeJobUseCase.completeJob(command);

            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
