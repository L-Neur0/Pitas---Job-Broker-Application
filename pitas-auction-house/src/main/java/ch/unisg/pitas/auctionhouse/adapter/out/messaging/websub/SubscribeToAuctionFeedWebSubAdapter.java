package ch.unisg.pitas.auctionhouse.adapter.out.messaging.websub;

import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Component
@Profile("http-websub")
public class SubscribeToAuctionFeedWebSubAdapter implements SubscribeToAuctionFeedPort {

    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedWebSubAdapter.class);

    @Autowired
    private ConfigProperties config;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void subscribeToFeed(Auction.AuctionFeedId feedId) {
        LOGGER.info("Subscribing to auction feed via WebSub: " + feedId.getValue());

        // Step 1: Send a request to retrieve the auction feed to discover hubs and the topic URL
        String topic = "";
        List<String> discoveredHubs = new ArrayList<>();

        try {
            // Send HTTP GET request to fetch the auction feed
            ResponseEntity<String> response = restTemplate.getForEntity(feedId.getValue(), String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                // Extract hubs and topic from the Link headers
                List<String> linkHeaders = response.getHeaders().get("Link");
                if (linkHeaders != null) {
                    for (String link : linkHeaders) {
                        if (link.contains("rel=\"hub\"")) {
                            String hubUrl = extractUrlFromLinkHeader(link);
                            discoveredHubs.add(hubUrl);
                            LOGGER.info("Discovered Hub: " + hubUrl);
                        }
                        if (link.contains("rel=\"self\"")) {
                            topic = extractUrlFromLinkHeader(link);
                            LOGGER.info("Discovered Topic: " + topic);
                        }
                    }
                }
            } else {
                LOGGER.error("Failed to retrieve auction feed. HTTP Status: " + response.getStatusCode());
                return;
            }
        } catch (Exception e) {
            LOGGER.error("Error retrieving auction feed: " + e.getMessage());
            return;
        }

        if (discoveredHubs.isEmpty() || topic.isEmpty()) {
            LOGGER.error("No hubs or topic found in the auction feed response.");
            return;
        }

        // Step 2: Iterate over discovered hubs and send subscription requests
        for (String hubUri : discoveredHubs) {
            try {
                sendSubscriptionRequest(hubUri, topic);
            } catch (Exception e) {
                LOGGER.error("Failed to subscribe to hub: " + hubUri, e);
            }
        }
    }

    /**
     * Sends a subscription request to a WebSub hub.
     *
     * @param hubUri the URI of the hub
     * @param topic  the topic URL
     */
    private void sendSubscriptionRequest(String hubUri, String topic) {
        String callbackUrl = config.getProperty("auction.house.uri") + "auctions/notifications/";

        // Prepare the request payload
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("hub.callback", callbackUrl);
        requestBody.put("hub.mode", "subscribe");
        requestBody.put("hub.topic", topic);

        // Convert requestBody to URL-encoded format
        String encodedRequestBody = requestBody.keySet().stream()
            .map(key -> key + "=" + URLEncoder.encode(requestBody.get(key), StandardCharsets.UTF_8))
            .collect(Collectors.joining("&"));

        // Prepare HTTP headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/x-www-form-urlencoded");

        // Send POST request using RestTemplate
        HttpEntity<String> entity = new HttpEntity<>(encodedRequestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(hubUri, entity, String.class);
            if (response.getStatusCodeValue() == 202) {
                LOGGER.info("Subscription request to hub " + hubUri + " was successful.");
            } else {
                LOGGER.warn("Subscription request to hub " + hubUri + " returned status: " + response.getStatusCode());
            }
        } catch (Exception e) {
            LOGGER.error("Error sending subscription request to hub: " + hubUri, e);
        }
    }

    /**
     * Extracts the URL from a Link header.
     *
     * @param linkHeader the Link header string
     * @return the extracted URL
     */
    private String extractUrlFromLinkHeader(String linkHeader) {
        int startIndex = linkHeader.indexOf('<') + 1;
        int endIndex = linkHeader.indexOf('>');
        return linkHeader.substring(startIndex, endIndex);
    }
}
