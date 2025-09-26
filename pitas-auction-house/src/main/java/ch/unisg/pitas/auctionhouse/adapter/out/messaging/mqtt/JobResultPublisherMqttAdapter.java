    package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SendJobFinishedEventPort;
//import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;

/**
 * Adapter responsible for publishing job results back to the original auction house via MQTT.
 * This adapter implements SendJobFinishedEventPort to maintain consistency with the existing job processing flow.
 */
@Component
@Profile("mqtt")
public class JobResultPublisherMqttAdapter implements SendJobFinishedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(JobResultPublisherMqttAdapter.class);
    private static final String BROKER_URL = "tcp://broker.hivemq.com:1883";

    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final AuctionHouseEventMqttDispatcher dispatcher;
//    private PitasMqttClient mqttClient;

//    @Autowired
//    private ConfigProperties config;

//    @Autowired
//    public JobResultPublisherMqttAdapter(AuctionHouseEventMqttDispatcher dispatcher) {
//        this.dispatcher = dispatcher;
//        try {
//            // config.getProperty("mqtt.broker")
//            this.mqttClient = PitasMqttClient.getInstance(URI.create(BROKER_URL), dispatcher);
//            this.mqttClient.connect();
//        } catch (Exception e) {
//            LOGGER.error("Failed to initialize MQTT client", e);
//        }
//    }

    /**
     * Publishes the job result back to the original auction house.
     * @param jobId The ID of the completed job
     * @param outputData The result data from job execution
     */
    @Override
    public void sendJobFinishedEvent(String jobId, String outputData) {
        try {
            // Format topic according to PITAS spec: auctions/<auctionId>/result
            String topic = String.format("auctions/%s/result", jobId);

            // Log the result publishing attempt
            LOGGER.info("\n=== Publishing Job Result ===\n" +
                    "Job ID: {}\n" +
                    "Output Data: {}\n" +
                    "Topic: {}\n" +
                    "===========================",
                jobId,
                outputData,
                topic);

            // Create payload according to PITAS specification
            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("auctionId", jobId);
            payload.put("outputData", outputData);

            String message = objectMapper.writeValueAsString(payload);

            // Publish with QoS 2 (Exactly once) as required by PITAS spec
            PitasMqttClient.getInstance().publishWithQos(
                topic,
                message,
                PitasMqttClient.QOS_EXACTLY_ONCE
            );

            LOGGER.info("Successfully published job result");

        } catch (Exception e) {
            LOGGER.error("Failed to publish job result via MQTT", e);
            throw new RuntimeException("Failed to publish job result", e);
        }
    }
}
