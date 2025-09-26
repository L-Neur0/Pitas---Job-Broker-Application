package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.ExternalAuctionHouseNotifierPort;
import org.springframework.stereotype.Component;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// extern auction house notifier for result.
// ###########################
// Delivery result notification
// ###########################

@Component
public class ExternalAuctionHouseNotifier implements ExternalAuctionHouseNotifierPort {

    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public void notifyExternalAuctionHouse(String resultCallback, String outputData) {
        try {
            String auctionId = extractAuctionId(resultCallback);
            System.out.println("auctionId extarcted in notifyExternalAuctionHouse: " + auctionId);
            if (auctionId == null || auctionId.isEmpty()) {
                throw new IllegalArgumentException("Invalid resultCallback URL. Could not extract auctionId.");
            }
            // Construct the notification payload
            JSONObject payload = new JSONObject();
            // Extract from callback if necessary
            System.out.println("auctionId: " + auctionId);
            System.out.println("outputData: " + outputData);
            payload.put("auctionId", auctionId);
            payload.put("outputData", outputData);

            // Append '/result' to the auction endpoint
            String notifyUrl = resultCallback;

            System.out.println("Payload: " + payload.toString());
            System.out.println("NotifyUrl: " + notifyUrl);
            // Build the HTTP POST request
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(notifyUrl))
                .header("Content-Type", "application/job-result+json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

            // Send the request
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                System.out.println("Successfully notified external auction house.");
            } else {
                System.err.println("Failed to notify external auction house. Status: " + response.statusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error notifying external auction house", e);
        }
    }

    //TODO: come up with something better
    private String extractAuctionId(String callbackUrl) {
        // Extract auctionId from the callback URL
        // Example: "https://pitas-group-2-2.com/auctions/123e4567-e89b-12d3-a456-42661417"
        // auctionId = "123e4567-e89b-12d3-a456-42661417"
        String[] parts = callbackUrl.split("/");
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equalsIgnoreCase("auctions")) {
                return parts[i + 1]; // The part right after "auctions"
            }
        }
        return null; // Return null if no auctionId is found
    }
}
