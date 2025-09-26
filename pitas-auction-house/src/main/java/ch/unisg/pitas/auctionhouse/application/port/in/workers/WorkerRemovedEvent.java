package ch.unisg.pitas.auctionhouse.application.port.in.workers;

import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry.WorkerIdentifier;
import ch.unisg.pitas.common.SelfValidating;
import lombok.Value;

import jakarta.validation.constraints.NotNull;

/**
 * Event that notifies the auction house that an worker has been removed from this PITAS application.
 */
@Value
public class WorkerRemovedEvent extends SelfValidating<WorkerRemovedEvent> {

    @NotNull
    private final WorkerIdentifier workerId;

    /**
     * Constructs an worker removed event.
     *
     * @param workerId the identifier of the worker that was removed from this PITAS application
     */
    public WorkerRemovedEvent(WorkerIdentifier workerId) {
        this.workerId = workerId;
        this.validateSelf();
    }
}
