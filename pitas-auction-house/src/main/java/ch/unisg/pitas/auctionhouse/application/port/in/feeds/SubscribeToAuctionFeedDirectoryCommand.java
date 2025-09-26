package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;
import java.net.URI;

/**
 * Command for subscribing to auction feeds discovered via the Auction House Resource Directory
 */
@Value
public class SubscribeToAuctionFeedDirectoryCommand extends SelfValidating<SubscribeToAuctionFeedDirectoryCommand> {

    @NotNull
    private final URI feedId;

    public SubscribeToAuctionFeedDirectoryCommand(URI feedId) {
        this.feedId = feedId;
        this.validateSelf();
    }
}
