package ch.unisg.pitas.scheduler.application.port.out;

import lombok.Getter;
import lombok.Setter;

public class LaunchAuctionCommand {

    public static final String MEDIA_TYPE = "application/json";

    @Getter @Setter
    private String jobId;

    @Getter @Setter
    private String jobUri;

    @Getter @Setter
    private String jobType;

    @Getter @Setter
    private Integer deadline;

    @Getter @Setter
    private String auctionStatus;

    public LaunchAuctionCommand(String jobUri, String jobType, Integer deadline, String auctionStatus ) {
        this.jobUri = jobUri;
        this.jobType = jobType;
        this.deadline = deadline;
        this.auctionStatus = auctionStatus;
    }
}
