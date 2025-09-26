package ch.unisg.pitas.auctionhouse.adapter.out.messaging.websub;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionStartedEvent;
import ch.unisg.pitas.common.ConfigProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * This class notifies a WebSub Hub that a new auction was started.
 */

@Primary
@Component
@Profile("http-websub")
public class PublishAuctionStartedEventWebSubAdapter implements AuctionStartedEventPort {

    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionStartedEventWebSubAdapter.class);

    @Autowired
    private ConfigProperties config;

    @Override
    public void publishAuctionStartedEvent(AuctionStartedEvent event) {
        LOGGER.info("Publishing auction started event via WebSub");

        Map<String, String> map = new HashMap<>();
        map.put("hub.url", config.getProperty("auction.house.uri")+ "auctions");
        map.put("hub.mode", "publish");

        String requestBody = map.keySet().stream()
            .map(key -> key + "=" + URLEncoder.encode(map.get(key), StandardCharsets.UTF_8))
            .collect(Collectors.joining("&"));

        LOGGER.info("Request parameter: " +requestBody);
        notifyHub(URI.create(config.getProperty("websub.hub.url.1")),requestBody);
        notifyHub(URI.create(config.getProperty("websub.hub.url.2")),requestBody);
    }

    public void notifyHub(URI webhub,String requestBody){
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(webhub)
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            LOGGER.info("AuctionStarted Event published " + response.toString());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
