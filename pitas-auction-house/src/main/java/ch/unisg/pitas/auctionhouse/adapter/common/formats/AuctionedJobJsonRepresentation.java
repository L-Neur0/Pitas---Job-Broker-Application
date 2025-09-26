package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

import java.net.URI;

/**
 * Used to expose a representation of the auctioned job to notify the winner.
 * Media Type: application/auctioned-job+json
 */

public class AuctionedJobJsonRepresentation {
    public static final String MEDIA_TYPE = "application/auctioned-job+json";

    @Getter @Setter
    private String jobId;

    @Getter @Setter
    private String jobName;

    @Getter @Setter
    private String jobType;

    @Getter @Setter
    private String inputData; // Optional field

    @Getter @Setter
    private int credits;

    @Getter @Setter
    private String resultCallback;

    public AuctionedJobJsonRepresentation(String jobId, String jobName, String jobType,
                                          String inputData, int credits, String resultCallback) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobType = jobType;
        this.inputData = inputData;
        this.credits = credits;
        this.resultCallback = resultCallback;
    }

    /**
     * Serializes an AuctionedJobJsonRepresentation instance to a JSON string.
     */
    public static String serialize(AuctionedJobJsonRepresentation job) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper.writeValueAsString(job);
    }

    /**
     * Deserializes a JSON string to an AuctionedJobJsonRepresentation instance.
     */
    public static AuctionedJobJsonRepresentation deserialize(String jobString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(jobString);

        return mapper.treeToValue(data, AuctionedJobJsonRepresentation.class);
    }
}
