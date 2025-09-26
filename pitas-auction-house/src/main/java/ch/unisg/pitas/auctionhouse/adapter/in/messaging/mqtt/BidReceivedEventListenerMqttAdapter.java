package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.BidJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.BidReceivedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.net.URI;
@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class BidReceivedEventListenerMqttAdapter implements AuctionHouseEventMqttListener {
    private static final Logger LOGGER = LogManager.getLogger(BidReceivedEventListenerMqttAdapter.class);
    private final BidReceivedEventHandler bidReceivedEventHandler;

    @Override
    public boolean handleEvent(MqttMessage message) {
        String payload = new String(message.getPayload());
        LOGGER.info("Received bid via MQTT: " + payload);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(payload);

            Bid bid = BidJsonRepresentation.deserialize(payload);
            LOGGER.info("Processing bid from " + bid.getBidderAuctionHouseUri());

            BidReceivedEvent bidReceivedEvent = new BidReceivedEvent(bid);
            return bidReceivedEventHandler.handleBidReceivedEvent(bidReceivedEvent, jsonNode.get("auctionId").asText());

        } catch (JsonProcessingException e) {
            LOGGER.error("Failed to process MQTT bid message: " + e.getMessage());
            return false;
        }
    }
}
