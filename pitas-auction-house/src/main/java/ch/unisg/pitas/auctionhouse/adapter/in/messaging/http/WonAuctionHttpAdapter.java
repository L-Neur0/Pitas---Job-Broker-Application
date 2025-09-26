package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionedJobJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.JobListPort;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.JobInformation;
import org.apache.logging.log4j.LogManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.apache.logging.log4j.Logger;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

// Auction won listeners, this is the IN endpoint for a won auction.
// This class is responsible for adding a job to the job list. It sends an HTTP

@RestController
@RequestMapping("/auctions")
public class WonAuctionHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(WonAuctionHttpAdapter.class);
    private final JobListPort jobListPort;

    public WonAuctionHttpAdapter(JobListPort jobListPort) {
        this.jobListPort = jobListPort;
    }

    @PostMapping("/{auctionId}/win")
    public ResponseEntity<Void> handleAuctionWon(
        @PathVariable String auctionId,
        @RequestBody AuctionedJobJsonRepresentation jobRepresentation
    ) {
        try {
            // Here I lose the original Job Id and the jobUri
            LOGGER.info("AUCTION WON!: auctionId: {}", auctionId);
            LOGGER.info("Adding job to the job list with auctionId: {}", auctionId);

            // I lack the  JobId  !!!!!
            JobInformation job = new JobInformation(
                jobRepresentation.getJobName(),
                jobRepresentation.getJobType(),
                jobRepresentation.getCredits(),
                jobRepresentation.getInputData(),
                // Why do i need the jobUri
                new String(jobRepresentation.getResultCallback())
            );

            System.out.println("Job passed to add has Job URI: "+job.getOriginalJobUri());
            // Actual adding job and triggers internal mechanism
            jobListPort.addJobToJobList(job);
            LOGGER.info("Successfully processed won auction for auctionId: {}", auctionId);

            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            LOGGER.error("Error processing won auction for auctionId: {}", auctionId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
