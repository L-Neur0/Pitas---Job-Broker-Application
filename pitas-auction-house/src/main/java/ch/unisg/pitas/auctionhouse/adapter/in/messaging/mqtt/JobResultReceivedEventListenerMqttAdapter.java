package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * This adapter listens for job results from auction winners.
 * It receives messages on the topic pattern: auctions/{auctionId}/result
 */
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class JobResultReceivedEventListenerMqttAdapter implements AuctionHouseEventMqttListener {
    private static final Logger LOGGER = LogManager.getLogger(JobResultReceivedEventListenerMqttAdapter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean handleEvent(MqttMessage message) {
        LOGGER.info("=== Starting to process job result message ===");

        try {
            // Convert MQTT message to string
            String payload = new String(message.getPayload());
            LOGGER.info("Raw MQTT payload received: {}", payload);

            // Parse the JSON message
            LOGGER.debug("Attempting to parse JSON payload...");
            JsonNode data = objectMapper.readTree(payload);
            LOGGER.debug("Successfully parsed JSON payload");

            // Extract and validate required fields
            LOGGER.debug("Checking for required fields in payload...");
            if (!data.has("auctionId")) {
                LOGGER.error("Missing required field 'auctionId' in payload");
                return false;
            }
            if (!data.has("outputData")) {
                LOGGER.error("Missing required field 'outputData' in payload");
                return false;
            }

            // Extract the data
            String auctionId = data.get("auctionId").asText();
            String outputData = data.get("outputData").asText();

            // Log all available fields for debugging
            LOGGER.info("\n=== Job Result Details ===\n" +
                            "Auction ID: {}\n" +
                            "Output Data: {}\n" +
                            "All Fields Present: {}\n" +
                            "QoS Level: {}\n" +
                            "Is Duplicate: {}\n" +
                            "Is Retained: {}\n" +
                            "===========================",
                    auctionId,
                    outputData,
                    data.fieldNames(),
                    message.getQos(),
                    message.isDuplicate(),
                    message.isRetained());


            // Process the result - implement your result handling logic here
            LOGGER.info("Successfully processed job result for auction: {}", auctionId);
            LOGGER.debug("Job output data: {}", outputData);

            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to handle job result. Stack trace:", e);
            LOGGER.error("Error details - Type: {}, Message: {}", e.getClass().getSimpleName(), e.getMessage());
            return false;
        } finally {
            LOGGER.info("=== Finished processing job result message ===\n");
        }
    }
}
