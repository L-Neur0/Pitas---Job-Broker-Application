package ch.unisg.pitas.auctionhouse.adapter.in.web;


import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.core.env.Environment;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Controller that handles HTTP requests for subscribing to auction feeds using dynamic decoupling
 * . This controller implements the {@link SubscribeToAuctionFeedUseCase} use case
 * using the {@link SubscribeToAuctionFeedCommand} command.
 */
//TODO: Improve flexibility and remove hardcoded selection of job types.

@RestController
@RequiredArgsConstructor
public class CrawlAuctionFeedsWebController {

    private static final Logger LOGGER = LogManager.getLogger(CrawlAuctionFeedsWebController.class);
    private final SubscribeToAuctionFeedUseCase subscribeToAuctionFeedUseCase;

    private final ArrayList<String> visitedAuctionHouses = new ArrayList<>();
    private final ArrayList<String> subscribedAuctionFeeds = new ArrayList<>();

    @Autowired
    private Environment environment;
    // Used when we remove the hard coded job types in the crawling.
    @Autowired
    private WorkerRegistry workerRegistry;

    @PostMapping(path = "/crawlAuctionFeeds/")
    public ResponseEntity<Void> initiateCrawling(@RequestBody(required = false) List<String> payload) {
        LOGGER.info("Crawling locations: " + payload);
        visitedAuctionHouses.clear();
        subscribedAuctionFeeds.clear();
        System.out.println(" REGISTRY: " + WorkerRegistry.getInstance().getRegistry());

        // Initialize auction houses list
        List<String> auctionHouses;
        if (payload != null) {
            auctionHouses = payload;
        } else {
            auctionHouses = new ArrayList<>();
            // Seeds
            addIfNotNull(auctionHouses, environment.getProperty("auction.house.group5-1.uri"));
            addIfNotNull(auctionHouses, environment.getProperty("auction.house.group5-2.uri"));
            addIfNotNull(auctionHouses, environment.getProperty("auction.house.group6-1.uri"));
        }

        for (String auctionHouse : auctionHouses) {
            crawlAuctionFeedUrl(auctionHouse);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    private void addIfNotNull(List<String> list, String value) {
        LOGGER.warn("Trying to add: " + value);
        if (value != null) {
            list.add(value);
        } else {
            LOGGER.warn("Property"+ value + " is null and will not be added to the list");
        }
    }

    private void crawlAuctionFeedUrl(String location) {

        // check if the location is correct
        if(visitedAuctionHouses.contains(location) || location.contains(environment.getProperty("auction.house.uri"))){
            LOGGER.info("Location already visited or not correct: " + location);
            return;
        }
        // If yes, subscribe
        visitedAuctionHouses.add(location);
        // Send
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(location))
            .GET() // Use GET instead of HEAD
            .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString()); // Use BodyHandlers.ofString() for GET
            if (response.statusCode() == 200) {
                for (String link : response.headers().allValues("link")) {
                    //TODO: Improve flexibility and remove hardcoded selection of job types;
                    // Now is like this beacuse of testing with different kinds of job Types

                    if (link.contains("rel=\"information+auctionhouse\"") || link.contains("rel=\"computation+auctionhouse\"")) {
                        LOGGER.info("Found link: " + link);
                        // Extract the URL from the Link header
                        String newLocation = link.split(">")[0].substring(1);

                        if (!subscribedAuctionFeeds.contains(newLocation)) {
                            LOGGER.info("Subscribing to new feed: " + newLocation);
                            SubscribeToAuctionFeedCommand command = new SubscribeToAuctionFeedCommand(new Auction.AuctionFeedId(newLocation));
                            subscribeToAuctionFeedUseCase.subscribeToFeed(command);
                            subscribedAuctionFeeds.add(newLocation);
                        }
                    }
                    // Recursive call to crawl the new resource, supposing that we still have a self link
                    if (!link.contains("rel=\"self\"") && !link.contains("rel=\"hub\"")) {
                        LOGGER.info("Crawling new auction feed from " + link.split(">")[0].substring(1));
                        crawlAuctionFeedUrl(link.split(">")[0].substring(1));
                    }else{
                        LOGGER.info("Not interested, skipping subscription " + link.split(">")[0].substring(1));
                    }
                }
            } else {
                LOGGER.error("Error for " + location + ": Unexpected status code " + response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            LOGGER.error("Error for " + location + ": " + e.getMessage(), e);
        }
    }
}
