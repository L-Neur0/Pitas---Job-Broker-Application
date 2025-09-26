package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

import org.springframework.stereotype.Component;

@Component
public interface AcceptWonAuctionUseCase {
    void acceptWonAuction(AcceptWonAuctionCommand command);
}

