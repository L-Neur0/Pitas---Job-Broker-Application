package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

import java.net.URI;

/**
 * Used to expose a representation of the state of an auction through an interface.
 *
 * This class is only meant as a starting point when defining a uniform HTTP API for the
 * Auction House. You should modify this class as you see fit!
 */
public class AuctionJsonRepresentation {
    public static final String MEDIA_TYPE = "application/json";

    @Getter @Setter
    private String auctionId;

    @Getter @Setter
    private String auctionHouseUri;

    @Getter @Setter
    private String jobUri;

    @Getter @Setter
    private String jobId;

    @Getter @Setter
    private String jobType;

    @Getter @Setter
    private Integer deadline;

    @Getter @Setter
    private Auction.Status status;

    public AuctionJsonRepresentation() {  }

    public AuctionJsonRepresentation(String auctionId, String auctionHouseUri, String jobUri,
            String jobType, Integer deadline, Auction.Status status) {
        this.auctionId = auctionId;
        this.auctionHouseUri = auctionHouseUri;
        this.jobUri = jobUri;
        this.jobType = jobType;
        this.deadline = deadline;
        this.status = status;
    }

    public AuctionJsonRepresentation(Auction auction) {
        this.auctionId = auction.getAuctionId().getValue();
        this.auctionHouseUri = auction.getAuctionHouseUri().getValue().toString();
        this.jobUri = auction.getJobUri().getValue().toString();
        this.jobType = auction.getJobType().getValue();
        this.deadline = auction.getDeadline().getValue();
        this.status = auction.getAuctionStatus().getValue();
    }

    public static String serialize(Auction auction) throws JsonProcessingException {
        AuctionJsonRepresentation representation = new AuctionJsonRepresentation(auction);

        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper.writeValueAsString(representation);
    }

    public static Auction deserialize(String auctionString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(auctionString);

        AuctionJsonRepresentation representation = mapper.treeToValue(data, AuctionJsonRepresentation.class);

        return new Auction(new Auction.AuctionId(representation.getAuctionId()),
            new Auction.AuctionHouseUri(URI.create(representation.getAuctionHouseUri())),
            new Auction.AuctionedJobUri(URI.create(representation.getJobUri())),
            new Auction.AuctionedJobType(representation.getJobType()),
            new Auction.AuctionDeadline(representation.getDeadline()),
            new Auction.AuctionStatus(representation.getStatus())
        );
    }
}
