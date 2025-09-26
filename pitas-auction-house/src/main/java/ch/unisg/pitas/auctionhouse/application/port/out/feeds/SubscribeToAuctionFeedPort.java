package ch.unisg.pitas.auctionhouse.application.port.out.feeds;

import ch.unisg.pitas.auctionhouse.domain.Auction;

/**
 * Port for subscribing to an auction feed
 */
public interface SubscribeToAuctionFeedPort {

    void subscribeToFeed(Auction.AuctionFeedId feedId);
}
