package ch.unisg.pitas.auctionhouse.adapter.in.messaging.websub;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.handler.AuctionStartedHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionStartedEvent;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

/**
 * Handles WebSub notifications for auction started events
 */
@RestController
@Profile("http-websub")
@RequiredArgsConstructor
public class AuctionStartedEventListenerWebSubAdapter {

    private static final Logger LOGGER = LogManager.getLogger(AuctionStartedEventListenerWebSubAdapter.class);
    private final AuctionStartedHandler auctionStartedHandler;
    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping(path = "/auctions/notifications/")
    public void handleAuctionStartedEvent(@RequestHeader HttpHeaders headers) {
        // Extract the 'self' URL from the Link headers
        String auctionHouseUrl = extractUrlFromLinkHeader(headers, "self");
        if (auctionHouseUrl == null) {
            LOGGER.error("Missing 'self' URL in the Link headers.");
            return;
        }
        LOGGER.info("Received WebSub notification for auction house: " + auctionHouseUrl);

        // Perform a GET request to retrieve all current auctions
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(URI.create(auctionHouseUrl), String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                LOGGER.error("Failed to retrieve auctions from: " + auctionHouseUrl + ". Status: " + response.getStatusCode());
                return;
            }
            // Parse the response and process each auction
            JSONObject responseObject = new JSONObject(response.getBody());
            JSONArray auctions = responseObject.getJSONArray("auctions");
            for (int i = 0; i < auctions.length(); i++) {
                JSONObject auctionJson = auctions.getJSONObject(i);
                Auction auction = new Auction(
                    new Auction.AuctionId(auctionJson.getString("auctionId")),
                    new Auction.AuctionHouseUri(URI.create(auctionHouseUrl + "/" + auctionJson.getString("auctionId"))),
                    new Auction.AuctionedJobType(auctionJson.getString("jobType")),
                    new Auction.AuctionDeadline(10000)
                );
                LOGGER.info("Processing auction: " + auction.getAuctionId().getValue());
                auctionStartedHandler.handleAuctionStartedEvent(new AuctionStartedEvent(auction));
            }
        } catch (Exception e) {
            LOGGER.error("Error retrieving or processing auctions from: " + auctionHouseUrl, e);
        }
    }

    /**
     * Extracts a URL with the specified rel attribute (e.g., "self") from the Link headers.
     *
     * @param headers the HTTP headers
     * @param rel the rel attribute to search for
     * @return the extracted URL, or null if not found
     */
    private String extractUrlFromLinkHeader(HttpHeaders headers, String rel) {
        var linkHeaders = headers.get("Link");
        if (linkHeaders == null) {
            LOGGER.error("No Link headers found.");
            return null;
        }

        var pattern = java.util.regex.Pattern.compile("<([^>]*)>\\s*;\\s*rel=\"?" + rel + "\"?");

        for (String header : linkHeaders) {
            var matcher = pattern.matcher(header);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }

        LOGGER.error("No Link header with rel='" + rel + "' found.");
        return null;
    }
}
