package ch.unisg.pitas.workers.adapter.out.web;

import ch.unisg.pitas.workers.application.port.out.DeliverResultToAuctionHousePort;
import ch.unisg.pitas.workers.domain.JobExecutionData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

// This class is responsible for delivering the result of a job to the auction house. It sends an HTTP
// POST request to the auction house service in pitas workers.

@Component
public class DeliverResultToAuctionHouseWebAdapter implements DeliverResultToAuctionHousePort {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${pitas.auction-house-baseuri}")
    private String auctionHouseBaseUri;

    @Override
    public void deliverResult(String resultCallback, JobExecutionData.OutputData outputData) {

        Map<String, String> resultPayload = new HashMap<>();
        // System.out.println("resultCallback in DeliverResultToAuctionHouseWebAdapter: " + resultCallback);
        resultPayload.put("resultCallback", resultCallback);
        resultPayload.put("outputData", outputData.getValue());

        // adjust port endpoint in auction house
        try {
            // System.out.println("Payload: " + resultPayload);
            URL url = new URL(auctionHouseBaseUri + "result-from-worker");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            String jsonInputString = objectMapper.writeValueAsString(resultPayload);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new RuntimeException("Failed to deliver result to auction house");
            }

            System.out.println("Result successfully delivered to own auction house.");
        } catch (Exception e) {
            throw new RuntimeException("Error delivering result to auction house", e);
        }
    }
}