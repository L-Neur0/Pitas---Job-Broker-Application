package ch.unisg.pitas.auctionhouse.adapter.common.clients;

import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionHouseEventMqttDispatcher;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.stereotype.Component;

/**
 * MQTT client implementation for PITAS auction house system.
 * This client handles all MQTT communication following the PITAS specification,
 * including different QoS levels for different message types and proper topic structures.
 */

public class PitasMqttClient {
    private static final Logger LOGGER = LogManager.getLogger(PitasMqttClient.class);

    // Singleton instance of the MQTT client
    private static PitasMqttClient pitasClient = null;

    // Core MQTT client components
    private MqttClient mqttClient;               // The underlying Paho MQTT client
    private final String mqttClientId;           // Unique identifier for this client
    private final URI brokerAddress;             // Address of the MQTT broker
    private final MessageReceivedCallback messageReceivedCallback;  // Handles incoming messages
    private final AuctionHouseEventMqttDispatcher dispatcher;      // Routes messages to appropriate handlers

    // QoS levels as defined in PITAS specification
    // QoS 1 (At least once) guarantees message delivery with possible duplicates
    public static final int QOS_AT_LEAST_ONCE = 1;  // Used for auctions and bids
    // QoS 2 (Exactly once) guarantees exactly-once message delivery
    public static final int QOS_EXACTLY_ONCE = 2;   // Used for winner notifications and results

    /**
     * Private constructor for singleton pattern.
     * Initializes the client with group-specific identifier and message handling components.
     *
     * @param brokerAddress MQTT broker URI
     * @param dispatcher Component that routes messages to appropriate handlers
     */
    private PitasMqttClient(URI brokerAddress, AuctionHouseEventMqttDispatcher dispatcher) {
        // Create client ID with group identifier (4-2) and random UUID for uniqueness
        this.mqttClientId = "pitas-group-4-2" + UUID.randomUUID().toString();
        this.brokerAddress = brokerAddress;
        this.mqttClient = null;  // Initialized on first connect
        this.messageReceivedCallback = new MessageReceivedCallback();
        this.dispatcher = dispatcher;
    }

    /**
     * Gets or creates the singleton instance of the MQTT client.
     * First call must provide broker address and dispatcher.
     */
    public static synchronized PitasMqttClient getInstance(URI brokerAddress,
                                                           AuctionHouseEventMqttDispatcher dispatcher) {
        if (pitasClient == null) {
            pitasClient = new PitasMqttClient(brokerAddress, dispatcher);
        }
        return pitasClient;
    }

    /**
     * Gets existing singleton instance. Throws exception if not yet initialized.
     */
    public static synchronized PitasMqttClient getInstance() {
        return pitasClient;
    }

    /**
     * Establishes connection to MQTT broker with specified connection options.
     * Also sets up message handling and subscribes to registered topics.
     */
    public void connect() throws MqttException {
        // Create MQTT client with persistence for reliable message delivery
        mqttClient = new MqttClient(brokerAddress.toASCIIString(), mqttClientId, new MemoryPersistence());

        // Configure connection settings
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);           // Don't persist session state
        options.setAutomaticReconnect(true);     // Auto reconnect on connection loss
        options.setKeepAliveInterval(60);        // Send keepalive every 60 seconds
        options.setConnectionTimeout(30);         // 30 second connection timeout

        // Connect and setup message handling
        mqttClient.connect(options);
        mqttClient.setCallback(messageReceivedCallback);

        // Subscribe to all topics registered with the dispatcher
        subscribeToAllRegisteredTopics();
    }

    /**
     * Cleanly disconnects from MQTT broker.
     */
    public void disconnect() throws MqttException {
        if (mqttClient != null && mqttClient.isConnected()) {
            mqttClient.disconnect();
        }
    }

    /**
     * Publishes a message with specified QoS level.
     * Automatically connects if not already connected.
     *
     * @param topic MQTT topic to publish to
     * @param message Message content
     * @param qos Quality of Service level (1 or 2 as per PITAS spec)
     */
    public void publishWithQos(String topic, String message, int qos) throws MqttException {
        if (mqttClient == null || !mqttClient.isConnected()) {
            connect();
        }

        MqttMessage mqttMessage = new MqttMessage(message.getBytes(StandardCharsets.UTF_8));
        mqttMessage.setQos(qos);
        mqttClient.publish(topic, mqttMessage);

        LOGGER.info("Published message to topic {} with QoS {}", topic, qos);
    }

    /**
     * Legacy publish method that defaults to QoS 1 (At least once).
     */
    public void publish(String topic, String message) throws MqttException {
        publishWithQos(topic, message, QOS_AT_LEAST_ONCE);
    }

    /**
     * Subscribes to an MQTT topic with appropriate QoS based on topic type.
     * Automatically connects if not already connected.
     */
    public void subscribeToTopic(String topic) throws MqttException {
        if (mqttClient == null || !mqttClient.isConnected()) {
            connect();
        }

        int qos = determineQosForTopic(topic);
        mqttClient.subscribe(topic, qos);
        LOGGER.info("Subscribed to topic {} with QoS {}", topic, qos);
    }

    /**
     * Determines appropriate QoS level based on topic pattern as per PITAS spec:
     * - QoS 2 for winner notifications and results
     * - QoS 1 for everything else
     */
    private int determineQosForTopic(String topic) {
        // Use regex to match topics requiring QoS 2
        if (topic.matches("auctions/.+/win.*") || topic.matches("auctions/.+/result.*")) {
            return QOS_EXACTLY_ONCE;
        }
        return QOS_AT_LEAST_ONCE;
    }

    /**
     * Subscribes to all topics registered with the dispatcher.
     */
    private void subscribeToAllRegisteredTopics() throws MqttException {
        for (String topic : dispatcher.getAllTopics()) {
            subscribeToTopic(topic);
        }
    }

    /**
     * Callback handler for MQTT events (connection loss, message arrival, delivery completion).
     */
    private class MessageReceivedCallback implements MqttCallback {
        @Override
        public void connectionLost(Throwable cause) {
            LOGGER.error("Connection to MQTT broker lost", cause);
            try {
                connect();  // Attempt immediate reconnection
            } catch (MqttException e) {
                LOGGER.error("Failed to reconnect", e);
            }
        }

        @Override
        public void messageArrived(String topic, MqttMessage message) {
            LOGGER.info("Received message for topic {}: {}",
                topic, new String(message.getPayload()));

            // Route message to appropriate handler via dispatcher
            if (topic != null && !topic.isEmpty()) {
                dispatcher.dispatchEvent(topic, message);
            }
        }

        @Override
        public void deliveryComplete(IMqttDeliveryToken token) {
            // Called when message delivery is complete
            // Could be used for delivery tracking if needed
        }
    }
}
