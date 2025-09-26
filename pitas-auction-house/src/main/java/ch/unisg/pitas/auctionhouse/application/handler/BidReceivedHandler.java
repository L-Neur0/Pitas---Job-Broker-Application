package ch.unisg.pitas.auctionhouse.application.handler;


import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidReceivedEventHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionNotFoundError;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import ch.unisg.pitas.common.ConfigProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.net.URISyntaxException;
import java.time.Instant;

/**
 * Handler for bid received started events.
 */
@Component
public class BidReceivedHandler implements BidReceivedEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(BidReceivedHandler.class);

    @Autowired
    private ConfigProperties config;

    @Autowired
    private PlaceBidForAuctionPort placeBidForAuctionPort;

    @Override
    public boolean handleBidReceivedEvent(BidReceivedEvent bidReceivedEvent, String auctionId) {
        Bid bid = bidReceivedEvent.getBid();

        try {
            System.out.println("Auction ID: " + auctionId);
            // Non trova l auction nel regisrty dall id
            Auction auction = AuctionRegistry.getInstance().getAuctionById(new Auction.AuctionId(auctionId));
            auction.addBid(bid);
            System.out.println("BID ADDED To auction: " + auctionId );

            return true;
        } catch (AuctionNotFoundError e) {
            LOGGER.error("Auction not found : " + auctionId);
            return false;
        }
}
}
