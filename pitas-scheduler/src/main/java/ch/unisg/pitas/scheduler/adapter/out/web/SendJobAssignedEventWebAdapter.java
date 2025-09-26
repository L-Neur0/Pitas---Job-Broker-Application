package ch.unisg.pitas.scheduler.adapter.out.web;

import ch.unisg.pitas.scheduler.domain.JobInformation;
import ch.unisg.pitas.scheduler.domain.WorkerInformation;
import ch.unisg.pitas.scheduler.application.port.out.SendJobAssignedEventPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class SendJobAssignedEventWebAdapter implements SendJobAssignedEventPort {

    @Value("${pitas.jobs-baseuri}")
    private String jobsBaseUri;

    private static final Logger logger = Logger.getLogger(SendJobAssignedEventWebAdapter.class.getName());
    private final ObjectMapper objectMapper = new ObjectMapper(); // Jackson ObjectMapper

    @Override
    public void sendJobAssignedEvent(JobInformation.JobId jobId, WorkerInformation.WorkerId workerId) {
        // Construct the URL for the PATCH request
        String url = jobsBaseUri + "jobs/" + jobId.getValue();
        logger.log(Level.INFO, "Sending PATCH request to URL: {0}", url);

        Map<String, Object>[] jsonPayload = new HashMap[2];
        jsonPayload[0] = new HashMap<>();
        jsonPayload[0].put("op", "replace");
        jsonPayload[0].put("path", "/jobStatus");
        jsonPayload[0].put("value", "ASSIGNED");
        jsonPayload[1] = new HashMap<>();
        jsonPayload[1].put("op", "replace");
        jsonPayload[1].put("path", "/serviceProvider");
        jsonPayload[1].put("value", "internal-worker-" + workerId.getValue());

        try {
            // Use Jackson to convert the payload to a properly formatted JSON string
            String requestBody = objectMapper.writeValueAsString(jsonPayload);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json-patch+json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            // Send the request and handle the response
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.log(Level.INFO, "Response status code: {0}", response.statusCode());
            logger.log(Level.INFO, "Response body: {0}", response.body());

            if (response.statusCode() != 200 && response.statusCode() != 204) {
                logger.log(Level.SEVERE, "Failed to send job assigned event. Response code: {0}", response.statusCode());
            }

        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Error processing JSON", e);
        } catch (IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Error sending PATCH request", e);
        }
    }
}
