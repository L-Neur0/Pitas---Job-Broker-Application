package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

/**
 * Event that notifies this auction house that an auction was started by another auction house.
 */
@Value
public class AuctionStartedEvent extends SelfValidating<AuctionStartedEvent> {

    @NotNull
    private final Auction auction;

    // I need the auction object
    public AuctionStartedEvent(Auction auction) {
         this.auction = auction;
        this.validateSelf();
    }
}
