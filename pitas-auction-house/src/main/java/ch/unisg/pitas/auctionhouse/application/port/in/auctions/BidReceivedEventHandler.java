package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;

public interface BidReceivedEventHandler {
    boolean handleBidReceivedEvent(BidReceivedEvent bidReceivedEvent, String auctionId);
}
