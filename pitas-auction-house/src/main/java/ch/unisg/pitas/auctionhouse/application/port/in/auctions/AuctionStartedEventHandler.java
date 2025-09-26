package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

public interface AuctionStartedEventHandler {

    boolean handleAuctionStartedEvent(AuctionStartedEvent auctionStartedEvent);
}
