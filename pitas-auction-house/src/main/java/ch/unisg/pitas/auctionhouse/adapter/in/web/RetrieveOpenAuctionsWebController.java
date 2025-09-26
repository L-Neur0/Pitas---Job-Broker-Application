package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

/**
 * Controller that handles HTTP requests for retrieving auctions hosted by this auction house that
 * are open for bids. This controller implements the {@link RetrieveOpenAuctionsUseCase} use case
 * using the {@link RetrieveOpenAuctionsQuery}.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveOpenAuctionsWebController {
    private final RetrieveOpenAuctionsUseCase retrieveAuctionListUseCase;
    private final Logger LOGGER = LogManager.getLogger(RetrieveOpenAuctionsWebController.class);

    @Autowired
    private Environment environment;
    @Value("${websub.hub.url.1}")
    private String hubUrl1;

    @Value("${websub.hub.url.2}")
    private String hubUrl2;

    @Value("${auction.house.self.url}")
    private String selfUrl;

    private final AuctionRegistry auctionRegistry = AuctionRegistry.getInstance();

    @Value("${auction.house.group5-1.uri}")
    private String auction_house_group5_1;
    @Value("${auction.house.group5-2.uri}")
    private String auction_house_group5_2;
    @Value("${auction.house.group6-1.uri}")
    private String auction_house_group6_1;


    /**
     * Handles HTTP GET requests to retrieve the auctions that are open. Note: you are free to modify
     * this handler as you see fit to reflect the discussions for the uniform HTTP API for the
     * auction house. You should also ensure that this handler has the exact behavior you would expect
     * from the defined uniform HTTP API (status codes, returned payload, HTTP headers, etc.).
     *
     * @return a representation of a collection with the auctions that are open for bids
     */
    @GetMapping(path = "/auctions", produces = "application/auction-list+json")
    public ResponseEntity<ObjectNode> retrieveOpenAuctions() {
        // Retrieve open auctions from the registry
        Collection<Auction> openAuctions =
            retrieveAuctionListUseCase.retrieveAuctions(new RetrieveOpenAuctionsQuery());
        LOGGER.info("Retrieved open auctions: {}", openAuctions);


        // Prepare the response headers
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.LINK, "<" + hubUrl1 + ">; rel=\"hub\"");
        headers.add(HttpHeaders.LINK, "<" + hubUrl2 + ">; rel=\"hub\"");
        headers.add(HttpHeaders.LINK, "<" + selfUrl + ">; rel=\"self\"");
        headers.add(HttpHeaders.LINK, "<" + selfUrl + ">; rel=\"information+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + selfUrl + ">; rel=\"computation+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + auction_house_group5_1 + ">; rel=\"information+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + auction_house_group5_1 + ">; rel=\"computation+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + auction_house_group5_2 + ">; rel=\"information+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + auction_house_group5_2 + ">; rel=\"computation+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + auction_house_group6_1 + ">; rel=\"entertainment+auctionhouse\"");
        headers.add(HttpHeaders.LINK, "<" + auction_house_group6_1 + ">; rel=\"computation+auctionhouse\"");


        // Serialize the auctions into the expected JSON format
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode responseNode = mapper.createObjectNode();
        ArrayNode auctionsArray = mapper.createArrayNode();

        for (Auction auction : openAuctions) {
            ObjectNode auctionNode = mapper.createObjectNode();
            auctionNode.put("auctionId", auction.getAuctionId().getValue());
            auctionNode.put("jobType", auction.getJobType().getValue());
            auctionsArray.add(auctionNode);
        }

        responseNode.set("auctions", auctionsArray);

        // Return the response
        return new ResponseEntity<>(responseNode, headers, HttpStatus.OK);
    }
}
