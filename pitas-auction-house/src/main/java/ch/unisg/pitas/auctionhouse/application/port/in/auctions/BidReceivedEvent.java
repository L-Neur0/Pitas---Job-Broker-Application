package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Value;


@Value
public class BidReceivedEvent extends SelfValidating<BidReceivedEvent> {

    @NotNull
    public final Bid bid;

    public BidReceivedEvent(Bid bid) {
        this.bid = bid;
        this.validateSelf();
    }
}
