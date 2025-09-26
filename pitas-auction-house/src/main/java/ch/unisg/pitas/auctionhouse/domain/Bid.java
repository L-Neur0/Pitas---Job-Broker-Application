package ch.unisg.pitas.auctionhouse.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Value;

import java.net.URI;

/**
 * Domain entity that models a bid.
 */
public class Bid {

    // Optional fields
//    @Getter
//    private final Auction.AuctionId auctionId;
//    @Getter
//    private final BidderName bidderName;
    @Getter
    private final Auction.AuctionHouseUri bidderAuctionHouseUri;
//    @Getter
//    private final BidderJobListUri bidderJobListUri;



    /**
     * Full constructor for other operations.
     */
    @JsonCreator
    public Bid(@JsonProperty("winCallback") Auction.AuctionHouseUri bidderAuctionHouseUri) {
        this.bidderAuctionHouseUri = bidderAuctionHouseUri;
    }


//    public Bid(Auction.AuctionHouseUri winCallback) {
////        this.auctionId = null;
////        this.bidderName = null;
//        this.bidderAuctionHouseUri = winCallback;
//        //this.bidderJobListUri = winCallback;
//    }

    /*
     * Definitions of Value Objects
     */

//    @Value
//    public static class BidderName {
//        private String value;
//    }

    @Value
    public static class BidderAuctionHouseUri {
        private URI value;
    }

//    @Value
//    public static class BidderJobListUri {
//        private URI value;
//    }


}
