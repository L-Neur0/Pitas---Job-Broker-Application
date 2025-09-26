package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWonEventPort;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.auctionhouse.domain.*;
import ch.unisg.pitas.common.ConfigProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service that implements the {@link LaunchAuctionUseCase} to start an auction. If a deadline is
 * specified for the auction, the service automatically closes the auction at the deadline. If a
 * deadline is not specified, the service closes the auction after 10s by default.
 */

@Component
public class StartAuctionService implements LaunchAuctionUseCase {
    private static final Logger LOGGER = LogManager.getLogger(StartAuctionService.class);

    private final static int DEFAULT_AUCTION_DEADLINE_MILLIS = 1000;

    // Event port used to publish an auction started event
    private final AuctionStartedEventPort auctionStartedEventPort;
    // Event port used to publish an auction won event
    private final AuctionWonEventPort auctionWonEventPort;

    private final ScheduledExecutorService service;
    private final AuctionRegistry auctions;

    @Autowired
    private ConfigProperties config;

    public StartAuctionService(AuctionStartedEventPort auctionStartedEventPort,
                               AuctionWonEventPort auctionWonEventPort
                              ) {
        this.auctionStartedEventPort = auctionStartedEventPort;
        this.auctionWonEventPort = auctionWonEventPort;
        this.auctions = AuctionRegistry.getInstance();
        this.service = Executors.newScheduledThreadPool(2);
        //this.notifyWinnerHttpAdapter = notifyWinnerHttpAdapter;
    }

    /**
     * Launches an auction.
     *
     * @param command the domain command used to launch the auction (see {@link LaunchAuctionCommand})
     * @return the launched auction
     */
    @Override
    public Auction.AuctionId launchAuction(LaunchAuctionCommand command) {
        // TODO: This by Ronny does not work, we had to hard code the milliseconds in the service.schedule()
        Auction.AuctionDeadline deadline = (command.getDeadline() == null) ?
            new Auction.AuctionDeadline(DEFAULT_AUCTION_DEADLINE_MILLIS) : command.getDeadline();

        // Create a new auction and add it to the auction registry
        Auction auction = new Auction(new Auction.AuctionHouseUri(config.getAuctionHouseUri()),
            command.getJobUri(), command.getJobType(), deadline);
        System.out.println("Auction with ID: " + auction.getAuctionId().getValue() + " launched.");
        auctions.addAuction(auction);

        // Schedule the closing of the auction at the deadline
        System.out.println("preparing closing the auction:" + auction.getAuctionId().getValue());
        System.out.println("Is executor shutdown: " + service.isShutdown());
        System.out.println("Is executor terminated: " + service.isTerminated());
        service.schedule(new CloseAuctionJob(auction.getAuctionId()), 30000,
            TimeUnit.MILLISECONDS);

        // Publish an auction started event
        // This is the notification for auction started

        AuctionStartedEvent auctionStartedEvent = new AuctionStartedEvent(auction, auction.getJobType(), auction.getAuctionHouseUri() );
        auctionStartedEventPort.publishAuctionStartedEvent(auctionStartedEvent);

        return auction.getAuctionId();
    }

    /**
     * This job closes the auction at the deadline and selects a winner if any bids were placed. It
     * also sends out associated events and commands.
     */
    private class CloseAuctionJob implements Runnable {
        Auction.AuctionId auctionId;

        public CloseAuctionJob(Auction.AuctionId auctionId) {
            System.out.println("CloseAuctionJob created");
            this.auctionId = auctionId;
        }

        @Override
        public void run() {
            System.out.println("RUNNNNNN");
            try {
                System.out.println("Closing auction with id: " + auctionId.getValue());
                Auction auction = auctions.getAuctionById(auctionId);

                // Select the winning bid
                // Randomly?????
                Optional<Bid> winningBid = auction.selectBid();
                auction.close();

                System.out.println("Selecting winning bid for: " + auction.getAuctionId().getValue());
                if (winningBid.isPresent()) {
                    // Publish the AuctionWonEvent
                    System.out.println("Auction #" + auction.getAuctionId().getValue() + " ended with a winning bid:" + winningBid.get().getBidderAuctionHouseUri().getValue());
                    AuctionWonEvent event = new AuctionWonEvent(winningBid.get());
                    auctionWonEventPort.publishAuctionWonEvent(event, auction.getJobUri(), auctionId);
                } else {
                    LOGGER.info("Auction #" + auction.getAuctionId().getValue() + "  with no bids.");
                }
            } catch (AuctionNotFoundError e) {
                LOGGER.error("Auction not found: " + auctionId.getValue(), e);
            }
        }
    }
}
