package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.net.URI;


@NoArgsConstructor
@Getter
public class BidJsonRepresentation {
    public static final String MEDIA_TYPE = "application/bid+json";

    private String winCallback;

    public BidJsonRepresentation(Bid bid) {
        this.winCallback = bid.getBidderAuctionHouseUri().getValue().toASCIIString();
    }

    public static String serialize(Bid bid) throws JsonProcessingException {
        BidJsonRepresentation representation = new BidJsonRepresentation(bid);

        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper.writeValueAsString(representation);
    }

    public static Bid deserialize(String json) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(json);

        BidJsonRepresentation representation = mapper.treeToValue(data, BidJsonRepresentation.class);

        return new Bid(
                new Auction.AuctionHouseUri(URI.create(representation.getWinCallback()))
        );

    }


}
