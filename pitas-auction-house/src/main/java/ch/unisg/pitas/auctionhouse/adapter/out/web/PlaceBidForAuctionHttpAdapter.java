package ch.unisg.pitas.auctionhouse.adapter.out.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.BidJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Adapter for placing bids via HTTP.
 */


@Component
@Profile("http-websub")
public class PlaceBidForAuctionHttpAdapter implements PlaceBidForAuctionPort {
    private static final Logger LOGGER = LogManager.getLogger(PlaceBidForAuctionHttpAdapter.class);

    @Override
    public void placeBid(Auction auction, Bid bid) {
        HttpClient client = HttpClient.newHttpClient();

        String auctionHouseUri = auction.getAuctionHouseUri().getValue().toString();
        //String auctionId = auction.getAuctionId().getValue();
        URI uri = URI.create(auctionHouseUri + "/bids");
        LOGGER.info("PLACING BID for auction {} at {}", auction.getAuctionId().getValue(), uri);

        try {
            String requestBody = BidJsonRepresentation.serialize(bid);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", BidJsonRepresentation.MEDIA_TYPE)
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            if (statusCode == 200 || statusCode == 201) {
                LOGGER.info("Bid placed successfully. Response: {}", response.body());
            } else if (statusCode == 404) {
                LOGGER.warn("Auction not found. Response: {}", response.body());
            } else {
                LOGGER.error("Unexpected response status: {}. Response: {}", statusCode, response.body());
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.error("Failed to place bid", e);
            Thread.currentThread().interrupt(); // Restore interrupted status
        }
    }
}

