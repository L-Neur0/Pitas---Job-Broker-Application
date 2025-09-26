package ch.unisg.pitas.auctionhouse.adapter.out.persistence;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Component;

import ch.unisg.pitas.auctionhouse.domain.Auction;

import java.util.HashMap;
import java.util.Map;

/**
 * This class is used to have a easy mapping between auctionId and jobId.
 */
@Component
public class AuctionToJobMappingRepository {

    private final Map<String, String> auctionToJobMap = new HashMap<>();

    // Store the mapping of auctionId to jobId
    public void saveMapping(Auction.AuctionId auctionId, Auction.@NotNull AuctionedJobUri jobUri) {
        String jobId = getJobIdFromUri(String.valueOf(jobUri));
        auctionToJobMap.put(auctionId.getValue(), jobId);
    }

    // Retrieve the jobId from JobUri
    public String getJobIdFromUri(String jobUri) {
        if (jobUri == null || jobUri.isEmpty()) {
            return null;
        }
        String[] parts = jobUri.split("/");
        return parts[parts.length - 1];
    }

    // Retrieve the jobId from auctionId
    public String getJobId(String auctionId) {
        return auctionToJobMap.get(auctionId);
    }
}
