package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

/**
 * Query used to retrieve an auction.
 */
@Value
public class RetrieveAuctionQuery extends SelfValidating<RetrieveAuctionQuery> {

    @NotNull
    private final Auction.AuctionId auctionId;

    public RetrieveAuctionQuery(Auction.AuctionId auctionId) {
        this.auctionId = auctionId;
        this.validateSelf();
    }
}
