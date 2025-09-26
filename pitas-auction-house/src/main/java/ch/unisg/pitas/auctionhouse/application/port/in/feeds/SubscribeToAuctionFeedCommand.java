package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

/**
 * Command for subscribing to auction feeds discovered via the Auction House Resource Directory
 */
@Value
public class SubscribeToAuctionFeedCommand extends SelfValidating<SubscribeToAuctionFeedCommand> {

    @NotNull
    private final Auction.AuctionFeedId feedId;

    public SubscribeToAuctionFeedCommand(Auction.AuctionFeedId feedId) {
        this.feedId = feedId;
        this.validateSelf();
    }
}
