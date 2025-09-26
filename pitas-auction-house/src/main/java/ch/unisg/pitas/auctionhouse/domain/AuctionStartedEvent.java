package ch.unisg.pitas.auctionhouse.domain;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

/**
 * A domain event that models an auction has started.
 */
public class AuctionStartedEvent {
    @Getter
    private Auction auction;
    @Getter
    private final Auction.AuctionedJobType jobType;
    @Getter
    private final Auction.AuctionHouseUri bidCallbackUrl;


    public AuctionStartedEvent(Auction auction, Auction.AuctionedJobType jobType, Auction.AuctionHouseUri bidCallbackUrl) {
        this.auction = auction;
        this.jobType = jobType;
        this.bidCallbackUrl = bidCallbackUrl;
    }
}

