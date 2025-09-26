
    package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.JobInformation;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.JobListPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("mqtt")
public class AuctionWonEventListenerMqttAdapter implements AuctionHouseEventMqttListener {
    private static final Logger LOGGER = LogManager.getLogger(AuctionWonEventListenerMqttAdapter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JobListPort jobListPort;

    // Constructor injection of JobListPort
    public AuctionWonEventListenerMqttAdapter(JobListPort jobListPort) {
        this.jobListPort = jobListPort;
    }

    @Override
    public boolean handleEvent(MqttMessage message) {
        try {
            String payload = new String(message.getPayload());
            LOGGER.info("Received win notification: {}", payload);

            // Parse the job details from MQTT message
            JsonNode data = objectMapper.readTree(payload);

            // Create JobInformation object just like in HTTP adapter
            JobInformation job = new JobInformation(
                data.get("jobName").asText(),
                data.get("jobType").asText(),
                data.get("credits").asInt(),
                data.has("inputData") ? data.get("inputData").asText() : null,
                // Store job origin for result callback
                "auctions/" + data.get("auctionId").asText() + "/result"
            );

            LOGGER.info("Adding job to job list with type: {}", job.getJobType());

            // Add job to job list - same as HTTP
            jobListPort.addJobToJobList(job);

            LOGGER.info("Successfully processed won auction. Job added to processing queue.");
            return true;

        } catch (Exception e) {
            LOGGER.error("Failed to handle win notification", e);
            return false;
        }
    }
}
