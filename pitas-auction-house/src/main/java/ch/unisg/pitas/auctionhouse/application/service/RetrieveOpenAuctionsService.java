package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionRegistry;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * Service that implements {@link RetrieveOpenAuctionsUseCase} to retrieve all auctions in this auction
 * house that are open for bids.
 */
@Component
public class RetrieveOpenAuctionsService implements RetrieveOpenAuctionsUseCase {

    @Override
    public Collection<Auction> retrieveAuctions(RetrieveOpenAuctionsQuery query) {
        return AuctionRegistry.getInstance().getOpenAuctions();
    }
}
