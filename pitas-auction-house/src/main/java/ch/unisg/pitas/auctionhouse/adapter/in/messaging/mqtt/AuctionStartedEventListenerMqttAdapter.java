package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionStartedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionStartedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class AuctionStartedEventListenerMqttAdapter implements AuctionHouseEventMqttListener {
    private static final Logger LOGGER = LogManager.getLogger(AuctionStartedEventListenerMqttAdapter.class);
    private final AuctionStartedEventHandler auctionStartedEventHandler;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public static String currentAuctionId;

    @Override
    public boolean handleEvent(MqttMessage message) {
        String payload = new String(message.getPayload());
        LOGGER.info("Received auction started event via MQTT: " + payload);

        try {
            JsonNode jsonNode = objectMapper.readTree(payload);
            currentAuctionId = jsonNode.get("auctionId").asText();
            LOGGER.info("Extracted auction ID: " + currentAuctionId);
            return true;
        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to parse auction message", e);
            return false;
        }
    }
}
