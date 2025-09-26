package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface ExternalAuctionHouseNotifierPort {
     void notifyExternalAuctionHouse(String resultCallback, String outputData) ;

    }
