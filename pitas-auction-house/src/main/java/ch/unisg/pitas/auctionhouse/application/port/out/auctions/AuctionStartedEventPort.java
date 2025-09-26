package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.AuctionStartedEvent;

/**
 * Port for sending out auction started events
 */


public interface AuctionStartedEventPort {

    void publishAuctionStartedEvent(AuctionStartedEvent event);
}
