package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWonEventPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionWonEvent;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
@Profile("mqtt")
public class AuctionWonEventMqttAdapter implements AuctionWonEventPort {
    private static final Logger LOGGER = LogManager.getLogger(AuctionWonEventMqttAdapter.class);
    private static final String BROKER_URL = "tcp://broker.hivemq.com:1883";
    private final ObjectMapper objectMapper = new ObjectMapper();
    //    private final AuctionHouseEventMqttDispatcher dispatcher;
    private PitasMqttClient mqttClient;

//    @Autowired
//    public AuctionWonEventMqttAdapter(AuctionHouseEventMqttDispatcher dispatcher) {
//        this.dispatcher = dispatcher;
//        try {
//            this.mqttClient = PitasMqttClient.getInstance(URI.create(BROKER_URL), dispatcher);
//            this.mqttClient.connect();
//        } catch (Exception e) {
//            LOGGER.error("Failed to initialize MQTT client", e);
//        }
//    }

    @Override
    public void publishAuctionWonEvent(AuctionWonEvent event, Auction.AuctionedJobUri auctionedJobUri, Auction.AuctionId auctionedJobId) {
        try {
            Bid winningBid = event.getWinningBid();
            // Extract group ID from bidder URI path
            String bidderGroup = winningBid.getBidderAuctionHouseUri().getValue().getPath().split("/")[1];
            String topic = String.format("auctions/%s/win", bidderGroup);

            LOGGER.info("\n=== Winner Notification Details ===\n" +
                    "Bidder URI: {}\n" +
                    "Topic: {}\n" +
                    "Job URI: {}\n" +
                    "===========================",
                winningBid.getBidderAuctionHouseUri().getValue(),
                topic,
                auctionedJobUri.getValue());

            ObjectNode payload = objectMapper.createObjectNode();
            // Use the URI path components to extract relevant information
            String jobPath = auctionedJobUri.getValue().getPath();
            String[] pathParts = jobPath.split("/");
            String jobId = pathParts[pathParts.length - 1];

            payload.put("auctionId", jobId);
            payload.put("jobName", "Job-" + jobId);
            payload.put("jobType", pathParts.length > 2 ? pathParts[2] : "unknown");
            payload.put("inputData", "");
            payload.put("credits", 42);
            payload.put("jobOrigin", "pitas-group-4-2");

            String message = objectMapper.writeValueAsString(payload);
            PitasMqttClient.getInstance().publishWithQos(topic, message, PitasMqttClient.QOS_EXACTLY_ONCE);

            LOGGER.info("Published win notification: {}", message);
        } catch (Exception e) {
            LOGGER.error("Failed to publish auction won event", e);
            throw new RuntimeException("Failed to publish auction won event", e);
        }
    }
}
