package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionStartedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionStartedEventHandler;
import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import ch.unisg.pitas.common.ConfigProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;

/**
 * Handler for auction started events. This handler will automatically bid in any auction for a
 * job of known type, i.e. a job for which the auction house knows an worker is available.
 */
@Component
public class AuctionStartedHandler implements AuctionStartedEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(AuctionStartedHandler.class);

    @Autowired
    private ConfigProperties config;

    @Value("${auction.house.uri}")
    private String auctionHouseUri;

    @Autowired
    private PlaceBidForAuctionPort placeBidForAuctionPort;

    /**
     * Handles an auction started event and bids in all auctions for jobs of known types.
     *
     * @param auctionStartedEvent the auction started domain event
     * @return true unless a runtime exception occurs
     */
    @Override
    public boolean handleAuctionStartedEvent(AuctionStartedEvent auctionStartedEvent) {
        Auction auction = auctionStartedEvent.getAuction();
        System.out.println("I HAVE THE FOLLOWING WORKERS IN MY REGISTRY: " + WorkerRegistry.getInstance().getRegistry());

        if (WorkerRegistry.getInstance().containsJobType(auction.getJobType())) {
            LOGGER.info("Placing bid for job "+
                //+ auction.getJobUri().getValue() +
                " of type "
                + auction.getJobType().getValue() + " in auction " + auction.getAuctionId().getValue()
                + " from auction house " + auction.getAuctionHouseUri().getValue().toString());
            Auction.AuctionHouseUri WinCallbackUri = new Auction.AuctionHouseUri(URI.create(auctionHouseUri + "auctions/"+ auction.getAuctionId().getValue().toString() + "/win"));
            Bid bid = new Bid(WinCallbackUri);
            System.out.println("URIIIIIIII: " + auction.getAuctionHouseUri().getValue().toString());

            placeBidForAuctionPort.placeBid(auction, bid);
            // The all decide bid service has to be here
        } else {
            LOGGER.info("Cannot execute this job type: " + auction.getJobType().getValue());
        }

        return true;
    }
}
