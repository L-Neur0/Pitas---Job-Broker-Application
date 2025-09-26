//package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;
//import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.JobResultReceivedEventListenerMqttAdapter;
//import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
//import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
//import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.BidReceivedEventListenerMqttAdapter;
//import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
//import ch.unisg.pitas.auctionhouse.domain.AuctionStartedEvent;
//import ch.unisg.pitas.common.ConfigProperties;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.node.ObjectNode;
//import lombok.RequiredArgsConstructor;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Component;
//import java.util.Random;
//import java.util.concurrent.Executors;
//import java.util.concurrent.ScheduledExecutorService;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicInteger;
//import java.util.List;

//import java.net.URI;
//
//@Component
//@Profile("mqtt")
//@RequiredArgsConstructor
//public class PublishAuctionStartedEventMqttAdapter implements AuctionStartedEventPort {
//    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionStartedEventMqttAdapter.class);
//    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final AuctionHouseEventMqttDispatcher dispatcher;
//    private final ConfigProperties config;
//    private final BidReceivedEventListenerMqttAdapter bidReceivedEventListenerMqttAdapter;
//    private final JobResultReceivedEventListenerMqttAdapter jobResultReceivedEventListenerMqttAdapter;
//
//    @Override
//    public void publishAuctionStartedEvent(AuctionStartedEvent event) {
//        try {
//            String auctionId = event.getAuction().getAuctionId().getValue();
//            String jobType = event.getAuction().getJobType().getValue();
//            String topic = String.format("auctions/%s", jobType);
//            String bidTopic = String.format("auctions/%s/bids", auctionId);
//
//
//
//            // Register for bids
//            dispatcher.registerTopicAndListener(bidTopic, bidReceivedEventListenerMqttAdapter);
//
//            //register for results:
//
//            String resultTopic = String.format("auctions/%s/result", auctionId);
//            dispatcher.registerTopicAndListener(resultTopic, jobResultReceivedEventListenerMqttAdapter);
//
//
//            LOGGER.info("Successfully registered for results on topic: {}", resultTopic);
//            // Get MQTT client instance
//            final PitasMqttClient mqttClient = PitasMqttClient
//                .getInstance(config.getMqttBrokerAddress(), dispatcher);
//
//            // Important: Explicitly subscribe to the new bid topic
//            mqttClient.subscribeToTopic(bidTopic);
//            // subscribe to the new result topic
//            mqttClient.subscribeToTopic(resultTopic);
//
//
//            // Start auction in bid listener
//            bidReceivedEventListenerMqttAdapter.startAuction(auctionId, jobType, mqttClient);
//
//            // Publish auction announcement
//            ObjectNode payload = objectMapper.createObjectNode();
//            payload.put("auctionId", auctionId);
//
//            String message = objectMapper.writeValueAsString(payload);
//            mqttClient.publishWithQos(topic, message, PitasMqttClient.QOS_AT_LEAST_ONCE);
//
//            LOGGER.info("Published auction payload: {}", message);
//            LOGGER.info("Successfully registered for bids on topic: {}", bidTopic);
//
//        } catch (Exception e) {
//            LOGGER.error("Failed to publish auction started event", e);
//            throw new RuntimeException("Failed to publish auction event", e);
//        }
//    }
//}
package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.BidReceivedEventListenerMqttAdapter;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.auctionhouse.domain.AuctionStartedEvent;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class PublishAuctionStartedEventMqttAdapter implements AuctionStartedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionStartedEventMqttAdapter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ConfigProperties config;
    private final AuctionHouseEventMqttDispatcher dispatcher;
    private final BidReceivedEventListenerMqttAdapter bidReceivedEventListenerMqttAdapter;

    @Override
    public void publishAuctionStartedEvent(AuctionStartedEvent event) {
        LOGGER.info("Starting to publish auction event via MQTT");

        try {
            PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), dispatcher);
            String auctionId = event.getAuction().getAuctionId().getValue();
            String jobType = event.getAuction().getJobType().getValue();
            String topic = String.format("auctions/%s", jobType);
            String bidTopic = String.format("auctions/%s/bids", auctionId);

            // Register for bids
            dispatcher.registerTopicAndListener(bidTopic, bidReceivedEventListenerMqttAdapter);

            // Create auction announcement payload
            ObjectNode payload = objectMapper.createObjectNode();
            payload.put("auctionId", auctionId);

            // Convert payload to JSON string
            String message = objectMapper.writeValueAsString(payload);

            // Publish message with QoS 1 (at least once delivery)
            mqttClient.publishWithQos(topic, message, PitasMqttClient.QOS_AT_LEAST_ONCE);

            LOGGER.info("Successfully published auction announcement. Topic: {}, Payload: {}", topic, message);
        } catch (Exception e) {
            LOGGER.error("Failed to publish auction announcement", e);
            throw new RuntimeException("Failed to publish auction event", e);
        }
    }
}


