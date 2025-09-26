package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionNotificationDto;
import ch.unisg.pitas.auctionhouse.application.handler.AuctionStartedHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionStartedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Controller that handles HTTP requests for receiving  notifications when from external auction houses launched auctions
 * based on the uniform API.
 */

@RestController
@RequestMapping("/auctions")
public class AuctionNotificationHttpAdapter {

    private static final Logger LOGGER = LogManager.getLogger(AuctionNotificationHttpAdapter.class);
    AuctionStartedHandler auctionStartedHandler = new AuctionStartedHandler();

    @PostMapping("/{jobType}")
    public ResponseEntity<Void> receiveAuctionNotification(
        @PathVariable String jobType,
        @RequestBody AuctionNotificationDto notification) {

        LOGGER.info("Received auction notification for job type: {}", jobType);

        // Transform the incoming DTO into a command for the core
        // The deadline is hardcoded for testing reasons
        AuctionStartedEvent command = new AuctionStartedEvent(
            new Auction(
                new Auction.AuctionId(notification.getAuctionId()),
                new Auction.AuctionHouseUri(URI.create(notification.getBidCallback())),
                new Auction.AuctionedJobType(jobType),
                new Auction.AuctionDeadline(60000)
            )
        );

        auctionStartedHandler.handleAuctionStartedEvent(command);

        return ResponseEntity.ok().build();
    }
}
