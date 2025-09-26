package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.CompleteJobCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.CompleteJobUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SendJobFinishedEventPort;
import org.springframework.stereotype.Service;

@Service
public class CompleteJobService implements CompleteJobUseCase {
    private final SendJobFinishedEventPort sendJobFinishedEventPort;


    public CompleteJobService(SendJobFinishedEventPort sendJobFinishedEventPort) {
        this.sendJobFinishedEventPort = sendJobFinishedEventPort;
    }

    @Override
    public void completeJob(CompleteJobCommand command) {
        // Send job finished event to the PITAS Job Module
        sendJobFinishedEventPort.sendJobFinishedEvent(command.getJobId(), command.getOutputData());

        System.out.println("Job result processed and job finished event sent for job auctioned : " + command.getJobId());
    }
}
