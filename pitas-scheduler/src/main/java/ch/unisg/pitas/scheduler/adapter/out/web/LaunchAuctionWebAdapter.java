package ch.unisg.pitas.scheduler.adapter.out.web;
import ch.unisg.pitas.scheduler.application.port.out.LaunchAuctionCommand;
import ch.unisg.pitas.scheduler.application.port.out.LaunchAuctionUseCase;
import ch.unisg.pitas.scheduler.domain.JobInformation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.logging.Logger;


@Component
public class LaunchAuctionWebAdapter implements LaunchAuctionUseCase {
    private static final Logger LOG = Logger.getLogger(LaunchAuctionWebAdapter.class.getName());

    private final Environment environment;

    @Value("${pitas.auction-house-baseuri}")
    private String auctionHouseBaseUri;

    public LaunchAuctionWebAdapter(Environment environment) {
        this.environment = environment;
    }

    @Override
    public Boolean launchAuction(LaunchAuctionCommand command) {
        var values = new HashMap<String, String>() {{
            put("jobUri", command.getJobUri());
            put("jobType", command.getJobType());
            put("deadline", command.getDeadline().toString());
        }};

        var objectMapper = new ObjectMapper();
        String requestBody = null;
        try {
            requestBody = objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        System.out.println(">>>>>>>Launching auction with request body: " + requestBody);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(auctionHouseBaseUri + "auctions/"))
                .header("content-type", LaunchAuctionCommand.MEDIA_TYPE)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201) {
                System.out.println("Auction launched at auction-house: " + response.headers());
                return true;
            } else {
                System.out.println("Auction could not be launched: ");
                System.out.println(response);
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Auction-house endpoint not available");
        }
        return false;
    }

}