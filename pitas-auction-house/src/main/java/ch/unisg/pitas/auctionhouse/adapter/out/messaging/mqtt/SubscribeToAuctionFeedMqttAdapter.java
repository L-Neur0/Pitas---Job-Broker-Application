package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;
import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionStartedEventListenerMqttAdapter;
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
import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionStartedEventListenerMqttAdapter;
import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Profile("mqtt")
@RequiredArgsConstructor

public class SubscribeToAuctionFeedMqttAdapter implements SubscribeToAuctionFeedPort {
    private final AuctionHouseEventMqttDispatcher dispatcher;
   private final AuctionStartedEventListenerMqttAdapter auctionStartedEventListenerMqttAdapter;
    private static final Logger LOGGER = LogManager.getLogger(ch.unisg.pitas.auctionhouse.adapter.out.messaging.websub.SubscribeToAuctionFeedWebSubAdapter.class);

    @Autowired
    private ConfigProperties config;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void subscribeToFeed(Auction.AuctionFeedId feedId) {
        LOGGER.info("Subscribing to auction feed via Mqtt: " + feedId.getValue());

        // Step 1: Send a request to retrieve the auction feed to discover hubs and the topic URL
        String topic = "";
        List<String> discoveredHubs = new ArrayList<>();

        try {
            // Send HTTP GET request to fetch the auction feed
            ResponseEntity<String> response = restTemplate.getForEntity(feedId.getValue(), String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                // Extract hubs and topic from the Link headers
                List<String> linkHeaders = response.getHeaders().get("Link");
                LOGGER.info("Discovered Hubs: " + discoveredHubs);
                if (linkHeaders != null) {
                    for (String link : linkHeaders) {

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
                dispatcher.registerTopicAndListener(feedId.getValue(), auctionStartedEventListenerMqttAdapter);
            } catch (Exception e) {
                LOGGER.error("Failed to subscribe to hub: " + hubUri, e);
            }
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
    //package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;
//
//import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
//import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
//import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionStartedEventListenerMqttAdapter;
//import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
//import ch.unisg.pitas.auctionhouse.domain.Auction;
//import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
//import ch.unisg.pitas.common.ConfigProperties;
//import lombok.RequiredArgsConstructor;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Component;
//
//@Component
//@Profile("mqtt")
//@RequiredArgsConstructor
//public class SubscribeToAuctionFeedMqttAdapter implements SubscribeToAuctionFeedPort {
//    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedMqttAdapter.class);
//
//    private final AuctionHouseEventMqttDispatcher dispatcher;
//    private final AuctionStartedEventListenerMqttAdapter auctionStartedEventListenerMqttAdapter;
//    private final ConfigProperties config;
//    private final AuctionRegistry auctionRegistry = AuctionRegistry.getInstance();
//
//
//    @Override
//    public void subscribeToFeed(Auction.AuctionFeedId feedId) {
//        LOGGER.info("Subscribing to auction feed via MQTT: " + feedId.getValue());
//
//        // 1. Register the auction feed topic and the listener with the MQTT event dispatcher
//        dispatcher.registerTopicAndListener(feedId.getValue(), auctionStartedEventListenerMqttAdapter);
//
//        // 2. Retrieve an instance of the PITAS MQTT client
//        PitasMqttClient pitasClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), dispatcher);
//
//        // 3. Use the PITAS MQTT client to subscribe to the topic
//        try {
//            pitasClient.subscribeToTopic(feedId.getValue());
//            LOGGER.info("Successfully subscribed to topic: {}", feedId.getValue());
//        } catch (Exception e) {
//            LOGGER.error("Failed to subscribe to auction feed", e);
//            throw new RuntimeException("Failed to subscribe to auction feed", e);
//        }
//    }
//}
