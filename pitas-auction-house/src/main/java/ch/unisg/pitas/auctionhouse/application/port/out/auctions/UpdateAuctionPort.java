package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.domain.Auction;

public interface UpdateAuctionPort {
    Auction loadAuctionById(String auctionId);
    void saveAuction(Auction auction);
}

// how to receive the messgae? >> how to update the job auctioned as executed and close the auction???
