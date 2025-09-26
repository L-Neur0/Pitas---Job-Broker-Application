package ch.unisg.pitas.auctionhouse.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.net.URI;
import java.util.*;
/**
 * Domain entity that models an auction.
 */
public class Auction {

    // Auctions have two possible states:
    // - open: waiting for bids
    // - closed: the auction deadline has expired, there may or may not be a winning bid
    public enum Status {
        OPEN, CLOSED
    }

    // One way to generate auction identifiers is incremental starting from 1. This makes identifiers
    // predictable, which can help with debugging when multiple parties are interacting, but it also
    // means that auction identifiers are not universally unique unless they are part of a URI.
    // An alternative would be to use UUIDs (see constructor).
    private static long AUCTION_COUNTER = 1;

    @Getter
    private AuctionId auctionId;

    @Getter
    private AuctionStatus auctionStatus;

    // URI that identifies the auction house that started this auction. Given a uniform, standard
    // HTTP API for auction houses, this URI can then be used as a base URI for interacting with
    // the identified auction house.
    @Getter
    private final AuctionHouseUri auctionHouseUri;

    // Identifier of the auction feed where this auction was started (can be null)
    @Getter @Setter
    private AuctionFeedId auctionFeedId;

    // URI that identifies the job for which the auction was launched. URIs are uniform identifiers
    // and can be referenced independent of context: because we have defined a uniform HTTP API for
    // PITAS-Jobs, we can dereference this URI to retrieve a complete representation of the
    // auctioned job.
    @Getter
    private final AuctionedJobUri jobUri;

    // The type of the job being auctioned. We could also retrieve the job type by dereferencing
    // the job's URI, but given that the bidding is defined primarily based on job types, knowing
    // the job type avoids an additional HTTP request.
    @Getter
    private final AuctionedJobType jobType;

    // The deadline by which bids can be placed. Once the deadline expires, the auction is closed.
    @Getter
    private final AuctionDeadline deadline;

    // Available bids.
    @Getter
    private final List<Bid> bids;


    /**
     * Constructs an auction.
     *
     * @param auctionHouseUri the URI of the auction hause that started the auction
     * @param jobUri the URI of the job being auctioned
     * @param jobType the type of the job being auctioned
     * @param deadline the deadline by which the auction is open for bids
     */
    public Auction(AuctionHouseUri auctionHouseUri, AuctionedJobUri jobUri,
                   AuctionedJobType jobType, AuctionDeadline deadline) {
        // Generates an incremental identifier
         //this.auctionId = new AuctionId("" + AUCTION_COUNTER ++);
        // As an alternative, we could also generate an UUID
        this.auctionId = new AuctionId(UUID.randomUUID().toString());

        this.auctionStatus = new AuctionStatus(Status.OPEN);

        this.auctionHouseUri = auctionHouseUri;
        this.jobUri = jobUri;
        this.jobType = jobType;

        this.deadline = deadline;
        this.bids = new ArrayList<>();
    }

    public Auction(AuctionId auctionId, AuctionHouseUri auctionHouseUri, AuctionedJobUri jobUri,
                   AuctionedJobType jobType, AuctionDeadline deadline, AuctionStatus status) {
        this.auctionId = auctionId;
        this.auctionHouseUri = auctionHouseUri;
        this.jobUri = jobUri;
        this.jobType = jobType;
        this.deadline = deadline;
        this.auctionStatus = status;
        this.bids = new ArrayList<>();
    }

    public Auction(AuctionId auctionId, AuctionHouseUri auctionHouseUri, AuctionedJobType jobType, AuctionDeadline deadline) {
        this.auctionId = auctionId;
        this.auctionHouseUri = auctionHouseUri;
        this.jobUri = null;
        this.jobType = jobType;
        this.deadline = deadline;
        this.bids = new ArrayList<>();
    }

    /**
     * Constructs an auction.
     *
     * @param auctionId the identifier of the auction
     * @param auctionHouseUri the URI of the auction hause that started the auction
     * @param jobUri the URI of the job being auctioned
     * @param jobType the type of the job being auctioned
     * @param deadline the deadline by which the auction is open for bids
     */
    public Auction(AuctionId auctionId, AuctionHouseUri auctionHouseUri, AuctionedJobUri jobUri,
            AuctionedJobType jobType, AuctionDeadline deadline) {
        this(auctionHouseUri, jobUri, jobType, deadline);
        this.auctionId = auctionId;
    }

    /**
     * Places a bid for this auction.
     *
     * @param bid the bid
     */
    public void addBid(Bid bid) {
        bids.add(bid);
    }

    /**
     * Selects a bid randomly from the bids available for this auction.
     *
     * @return a winning bid or Optional.empty if no bid was made in this auction.
     */
    public Optional<Bid> selectBid() {
        if (bids.isEmpty()) {
            return Optional.empty();
        }
        System.out.println("Selecting bid for auction #" + auctionId.getValue() + ". Total bids: " + bids.size());


        int index = new Random().nextInt(bids.size());
        return Optional.of(bids.get(index));
    }

    /**
     * Checks if the auction is open for bids.
     *
     * @return true if open for bids, false if the auction is closed
     */
    public boolean isOpen() {
        return auctionStatus.getValue() == Status.OPEN;
    }

    /**
     * Closes the auction. Called by the StartAuctionService after the auction deadline has expired.
     */
    public void close() {
        auctionStatus = new AuctionStatus(Status.CLOSED);
    }

    /*
     * Definitions of Value Objects
     */

    @Value
    public static class AuctionId {
        String value;
    }

    @Value
    public static class AuctionStatus {
        Status value;
    }

    @Value
    public static class AuctionHouseUri {
        URI value;
    }

    @Value
    public static class AuctionFeedId {
        String value;
    }

    @Value
    public static class AuctionedJobUri {
        URI value;
    }

    @Value
    public static class AuctionedJobType {
        String value;
    }

    @Value
    public static class AuctionDeadline {
        int value;
    }

}
