package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.AuctionWonEvent;
import ch.unisg.pitas.auctionhouse.domain.Auction;
/**
 * Port for sending out auction won events
 */
public interface AuctionWonEventPort {
    void publishAuctionWonEvent(AuctionWonEvent event, Auction.AuctionedJobUri auctionedJobUri, Auction.AuctionId auctionedJobId);
}
