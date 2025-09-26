package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.common.clients.PitasMqttClient;
import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionStartedEventListenerMqttAdapter;
import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.Bid;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component

@Profile("mqtt")
@RequiredArgsConstructor
public class PlaceBidForAuctionMqttAdapter implements PlaceBidForAuctionPort {
    private static final Logger LOGGER = LogManager.getLogger(PlaceBidForAuctionMqttAdapter.class);
    private final ConfigProperties config;

    @Override
    public void placeBid(Auction auction, Bid bid) {
        LOGGER.info("Sending bid via MQTT");

        try {
            PitasMqttClient mqttClient = PitasMqttClient.getInstance(config.getMqttBrokerAddress(), null);
            String topic = "auctions/" + AuctionStartedEventListenerMqttAdapter.currentAuctionId + "/bids";
            String payload = "{\"bidderId\": \"pitas-group-4-2\"}";

            mqttClient.publishWithQos(topic, payload, PitasMqttClient.QOS_AT_LEAST_ONCE);
            LOGGER.info("Bid published successfully to topic: " + topic);
        } catch (Exception e) {
            LOGGER.error("Failed to publish bid", e);
            throw new RuntimeException("Failed to publish bid via MQTT", e);
        }
    }
}
