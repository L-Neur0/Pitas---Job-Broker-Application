package ch.unisg.pitas.auctionhouse.application.port.in.workers;

import ch.unisg.pitas.auctionhouse.domain.Auction.AuctionedJobType;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry.WorkerIdentifier;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

/**
 * Event that notifies the auction house that an worker has been added to this PITAS application.
 */
@Value
public class WorkerAddedEvent extends SelfValidating<WorkerAddedEvent> {
    @NotNull
    private final WorkerIdentifier workerId;

    @NotNull
    private final AuctionedJobType jobType;

    /**
     * Constructs an worker added event.
     *
     * @param workerId the identifier of the worker that was added to this PITAS application
     */
    public WorkerAddedEvent(WorkerIdentifier workerId, AuctionedJobType jobType) {
        this.workerId = workerId;
        this.jobType = jobType;

        this.validateSelf();
    }
}
