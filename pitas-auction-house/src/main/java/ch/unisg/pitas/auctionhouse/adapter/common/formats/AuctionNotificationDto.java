package ch.unisg.pitas.auctionhouse.adapter.common.formats;

import ch.unisg.pitas.auctionhouse.domain.Auction;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
public class AuctionNotificationDto {
    @Getter
    @Setter
    private String auctionId; // Unique ID for the auction
    @Getter
    @Setter
    private String bidCallback; // URL for submitting bids
    @Getter
    @Setter
    private String jobType; // Type of job being auctioned
}

