package ch.unisg.pitas.scheduler.adapter.out.formatter;


import ch.unisg.pitas.scheduler.domain.JobInformation;
import lombok.Getter;
import lombok.Setter;

/**
 * This class represents the JSON representation of an auction.
 */
public class AuctionRepresentation{
    @Getter @Setter
    private String auctionHouseUri;

    @Getter @Setter
    private String jobUri;

    @Getter @Setter
    private String jobType;

    @Getter @Setter
    private Integer deadline;


    public AuctionRepresentation(String auctionHouseUri, String jobUri,
                                     String jobType, Integer deadline) {
        this.auctionHouseUri = auctionHouseUri;
        this.jobUri = jobUri;
        this.jobType = jobType;
        this.deadline = deadline;

    }
}

