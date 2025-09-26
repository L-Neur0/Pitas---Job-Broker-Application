package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionStartedEvent;
import org.springframework.beans.factory.annotation.Value;import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.json.JSONObject;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;


// This is the notification for new auction launched to others auction houses.
@Profile("http-websub")
@Component
public class PublishAuctionStartedEventHttpAdapter implements AuctionStartedEventPort {

    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionStartedEventHttpAdapter.class);

    @Value("${auction.houses.urls}")
    private String foreignAuctionHouses; // Load foreign auction house URLs from configuration

    @Override
    public void publishAuctionStartedEvent(AuctionStartedEvent event) {
        System.out.println("Publishing auction started event to other auction houses using HTTP");
        List<String> auctionHouseUrls = Arrays.asList(foreignAuctionHouses.split(","));
        HttpClient client = HttpClient.newHttpClient();

        // Construct the notification payload
        JSONObject notificationPayload = new JSONObject();
        notificationPayload.put("auctionId", event.getAuction().getAuctionId());
        notificationPayload.put("bidCallback", event.getBidCallbackUrl());
        // Notidying other auction houses about the new auction
        System.out.println("Notifying other auction houses about the new auction");

        auctionHouseUrls.forEach(baseUrl -> {
            try {
                // Construct the URL
                String notifyUrl = baseUrl + "auctions/" + event.getJobType();

                // Send the HTTP POST request
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(notifyUrl))
                    .header("Content-Type", "application/new-auction+json")
                    .POST(HttpRequest.BodyPublishers.ofString(notificationPayload.toString()))
                    .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200 || response.statusCode() == 201) {
                    LOGGER.info("Successfully notified auction house at " + notifyUrl);
                } else {
                    LOGGER.warn("Failed to notify auction house at " + notifyUrl + ". Status: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.error("Error notifying auction house at " + baseUrl, e);
            }
        });
    }
}

