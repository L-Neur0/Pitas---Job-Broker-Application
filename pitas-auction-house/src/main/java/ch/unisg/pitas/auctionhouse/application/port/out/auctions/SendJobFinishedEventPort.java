package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface SendJobFinishedEventPort {
    void sendJobFinishedEvent(String jobId, String outputData);
}
