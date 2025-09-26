package ch.unisg.pitas.auctionhouse.adapter.in.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.BidJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidReceivedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component
@Profile("http-websub")
@RequiredArgsConstructor
@RestController
public class BidReceivedListenerHttpAdapter {
    private final BidReceivedEventHandler bidReceivedEventHandler;

    private static final Logger LOGGER = LogManager.getLogger(BidReceivedListenerHttpAdapter.class);

    @PutMapping(path = "/auctions/{auctionId}/bids", consumes = BidJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<Void> handeBidReceivedEvent(@PathVariable("auctionId") String auctionId, @RequestBody String payload) {

        try {
            Bid bid = BidJsonRepresentation.deserialize(payload);
            System.out.println("Bid" + bid.toString());
            LOGGER.info("Bid placed for auction #" + auctionId + " by " + bid.getBidderAuctionHouseUri());

            BidReceivedEvent bidReceivedEvent = new BidReceivedEvent(bid);
            bidReceivedEventHandler.handleBidReceivedEvent(bidReceivedEvent, auctionId);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

