package ch.unisg.pitas.auctionhouse.application.port.in.auctions;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class CompleteJobCommand {
    private final String JobId;
    private final String outputData;
}
