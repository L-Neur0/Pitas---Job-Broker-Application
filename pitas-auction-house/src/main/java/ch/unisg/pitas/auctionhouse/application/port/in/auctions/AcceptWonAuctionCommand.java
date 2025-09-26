package ch.unisg.pitas.auctionhouse.application.port.in.auctions;



import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;


@Value
public class AcceptWonAuctionCommand extends SelfValidating<AcceptWonAuctionCommand> {
    @NotNull

    private final Auction.AuctionId auctionId;

    @NotNull
    private final Auction.AuctionedJobType jobType;

    private final Auction.AuctionHouseUri callbackUri;

    /**
     * Constructs the accept won auction command.
     *
     * @param auctionId the ID of the auction that was won
     * @param jobType the type of the job that was won
     * @param callbackUri the URI to call back to the auction house
     */
    public AcceptWonAuctionCommand(Auction.AuctionId auctionId, Auction.AuctionedJobType jobType,
                                   Auction.AuctionHouseUri callbackUri) {
        this.auctionId = auctionId;
        this.jobType = jobType;
        this.callbackUri = callbackUri;

        this.validateSelf();
    }


}
