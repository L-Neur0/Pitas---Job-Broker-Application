package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

/**
 * Used to represent the result of a job execution for delivery to the offering auction house.
 * Media Type: application/job-result+json
 */
public class JobResultJsonRepresentation {
    public static final String MEDIA_TYPE = "application/job-result+json";

    @Getter @Setter
    private String auctionId;

    @Getter @Setter
    private String outputData;

    public JobResultJsonRepresentation() { }

    public JobResultJsonRepresentation(String auctionId, String outputData) {
        this.auctionId = auctionId;
        this.outputData = outputData;
    }

    /**
     * Serializes a JobResultJsonRepresentation instance into a JSON string.
     *
     * @return a JSON string representation of the job result
     * @throws JsonProcessingException if the serialization fails
     */
    public static String serialize(JobResultJsonRepresentation jobResult) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper.writeValueAsString(jobResult);
    }

    /**
     * Deserializes a JSON string into a JobResultJsonRepresentation instance.
     *
     * @param jobResultString the JSON string representing the job result
     * @return a JobResultJsonRepresentation object
     * @throws JsonProcessingException if the deserialization fails
     */
    public static JobResultJsonRepresentation deserialize(String jobResultString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(jobResultString);

        return mapper.treeToValue(data, JobResultJsonRepresentation.class);
    }
}
