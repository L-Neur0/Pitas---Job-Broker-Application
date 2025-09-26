package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

/**
 * Command for launching an auction in this auction house.
 */
@Value
public class LaunchAuctionCommand extends SelfValidating<LaunchAuctionCommand> {
    @NotNull
    private final Auction.AuctionedJobUri jobUri;

    @NotNull
    private final Auction.AuctionedJobType jobType;

    private final Auction.AuctionDeadline deadline;

    /**
     * Constructs the launch auction command.
     *
     * @param jobUri the URI of the auctioned job
     * @param jobType the type of the auctioned job
     * @param deadline the deadline by which the auction should receive bids (can be null if none)
     */
    public LaunchAuctionCommand(Auction.AuctionedJobUri jobUri, Auction.AuctionedJobType jobType,
                                Auction.AuctionDeadline deadline) {
        this.jobUri = jobUri;
        this.jobType = jobType;
        this.deadline = deadline;

        this.validateSelf();
    }
}
