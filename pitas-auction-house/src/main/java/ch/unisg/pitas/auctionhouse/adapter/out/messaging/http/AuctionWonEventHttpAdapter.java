package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWonEventPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionWonEvent;
import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionedJobJsonRepresentation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * HTTP adapter to send auction won events, notifying the winner with job execution details.
 */
@Component
@Profile("http-websub")
public class AuctionWonEventHttpAdapter implements AuctionWonEventPort {

    private static final Logger LOGGER = LogManager.getLogger(AuctionWonEventHttpAdapter.class);

    @Autowired
    private Environment environment;

    @Override
    public void publishAuctionWonEvent(AuctionWonEvent event, Auction.AuctionedJobUri auctionedJobUri, Auction.AuctionId auctionId) {
        try {


            environment.getProperty("pitas.jobs-baseuri");
            String jobIdRetrieved = extractIdFromUrl(String.valueOf(auctionedJobUri.getValue()));
            // Step 1: Fetch the job details from the auctionedJobUri
            LOGGER.info("Fetching job details from URI: " + auctionedJobUri.getValue());
            URI newuri = URI.create(environment.getProperty("pitas.jobs-baseuri") +"jobs/" + jobIdRetrieved);
            System.out.println("New URI: " + newuri.toString());
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest requestJob = HttpRequest.newBuilder()
                .uri(newuri)
                .header("content-type", "application/job+json")
                .GET()
                .build();

            HttpResponse<String> retrievedJob = client.send(requestJob, HttpResponse.BodyHandlers.ofString());
           LOGGER.info("Response Status Code: " + retrievedJob.statusCode());
           LOGGER.info("Response Body: " + retrievedJob.body());

            // Step 2: Parse and modify the job details for notification
            JSONObject jobJson = new JSONObject(retrievedJob.body());
            String jobId = jobJson.getString("jobId");
            String jobName = jobJson.getString("jobName");
            String jobType = jobJson.getString("jobType");
            String inputData = jobJson.optString("inputData", null); // Optional field
            int credits = jobJson.getInt("maxCredits");
            String resultCallback = environment.getProperty("auction.house.uri") + "auctions/" + auctionId.getValue() + "/result";
            System.out.println("RESULTCALLBACK:"+resultCallback );

            // Create the AuctionedJobJsonRepresentation
            AuctionedJobJsonRepresentation jobRepresentation = new AuctionedJobJsonRepresentation(
                jobId, jobName, jobType, inputData, credits, resultCallback
            );

            // Step 3: Serialize the payload to JSON
            String notificationPayload = AuctionedJobJsonRepresentation.serialize(jobRepresentation);

            // Step 4: Send the winner notification
            System.out.println("Winner: " + event.getWinningBid().getBidderAuctionHouseUri().getValue());
            String winnerUri = String.valueOf(event.getWinningBid().getBidderAuctionHouseUri().getValue());
            LOGGER.info("Notifying winner at URI: " + winnerUri);
            HttpRequest notifyRequest = HttpRequest.newBuilder()
                .uri(URI.create(winnerUri))
                .header("content-type", AuctionedJobJsonRepresentation.MEDIA_TYPE)
                .POST(HttpRequest.BodyPublishers.ofString(notificationPayload))
                .build();


            HttpResponse<String> notifyResponse = client.send(notifyRequest, HttpResponse.BodyHandlers.ofString());

            if (notifyResponse.statusCode() == 200 || notifyResponse.statusCode() == 201) {
                LOGGER.info("Successfully notified winner. Response: " + notifyResponse.body());
            } else {
                LOGGER.error("Failed to notify winner. HTTP Status: " + notifyResponse.statusCode());
                LOGGER.error("Response Body: " + notifyResponse.body());
            }

        } catch (IOException | InterruptedException e) {
            LOGGER.error("Error during winner notification process", e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred", e);
        }
    }

    public static String extractIdFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null; // Handle null or empty URL
        }

        // Split the URL by "/" and return the last part
        String[] parts = url.split("/");
        if (parts.length > 0) {
            return parts[parts.length - 1];
        }

        return null; // Return null if splitting fails
    }
}
