package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionJsonRepresentation;
import ch.unisg.pitas.auctionhouse.adapter.out.persistence.AuctionToJobMappingRepository;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Controller that handles HTTP requests for launching auctions. This controller implements the
 * {@link LaunchAuctionUseCase} use case using the {@link LaunchAuctionCommand}.
 */
@RestController
@RequiredArgsConstructor
public class LaunchAuctionWebController {
    private static final Logger LOGGER = LogManager.getLogger(LaunchAuctionWebController.class);

    private final LaunchAuctionUseCase launchAuctionUseCase;
    private final AuctionToJobMappingRepository mappingRepository;

    @Autowired
    private final ConfigProperties config;

    /**
     * Handles HTTP POST requests for launching auctions.
     *
     * @param payload a representation of the auction to be launched
     * @return HTTP response
     */
    @PostMapping(path = "/auctions/", consumes = AuctionJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<String> launchAuction(@RequestBody AuctionJsonRepresentation payload) throws URISyntaxException {
        Auction.AuctionDeadline deadline = (payload.getDeadline() == null) ?
            null : new Auction.AuctionDeadline(payload.getDeadline());

        LaunchAuctionCommand command = new LaunchAuctionCommand(
            new Auction.AuctionedJobUri(URI.create(payload.getJobUri())),
            new Auction.AuctionedJobType(payload.getJobType()),
            deadline
        );

        // This command returns the created auction. We need the created auction to be able to
        // include a representation of it in the HTTP response.
        Auction.AuctionId auctionId = launchAuctionUseCase.launchAuction(command);
        LOGGER.info("Launched auction with identifier " + auctionId.getValue());
        System.out.println("Launched auction with identifier " + auctionId.getValue());

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add(HttpHeaders.LOCATION, config.getAuctionHouseUri()
            + "auctions/" + auctionId.getValue());

        //Add a sort of database with corresponding AuctionId and jobUri.
        mappingRepository.saveMapping(auctionId, command.getJobUri());
        // Additional logic for starting the auction
        System.out.println("Auction started for jobId: " + command.getJobUri());

        // Return a 201 Created status code and a representation of the created auction
        return new ResponseEntity<>(responseHeaders, HttpStatus.CREATED);
    }
}
