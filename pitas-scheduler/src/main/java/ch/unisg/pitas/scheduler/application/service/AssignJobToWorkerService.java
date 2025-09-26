package ch.unisg.pitas.scheduler.application.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ch.unisg.pitas.scheduler.application.port.in.AssignJobToWorkerCommand;
import ch.unisg.pitas.scheduler.application.port.in.AssignJobToWorkerUseCase;
import ch.unisg.pitas.scheduler.application.port.out.*;
import ch.unisg.pitas.scheduler.domain.JobInformation;
import ch.unisg.pitas.scheduler.domain.NoWorkerAvailableError;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.WorkerInformation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service("AssignJobToWorker")
public class AssignJobToWorkerService implements AssignJobToWorkerUseCase {

    private static final Logger logger = LoggerFactory.getLogger(AssignJobToWorkerService.class);

    private final GetJobInformationPort getJobInformationPort;
    private final GetWorkerInformationsPort getWorkerInformationsPort;
    private final ExecuteWorkerPort executeWorkerPort;
    private final SendJobAssignedEventPort sendJobAssignedEventPort;
    private final LaunchAuctionUseCase launchAuctionUseCase;

    @Value("${pitas.auction-house-baseuri}")
    private String auctionHouseBaseUri;

    @Override
    public void assignJobToWorker(Scheduler scheduler, AssignJobToWorkerCommand command) throws NoWorkerAvailableError {

        JobInformation jobInformation = getJobInformationPort.getJobInformation(command.getJobId());
        // It was a list before
        WorkerInformation workerInformations = getWorkerInformationsPort.getWorkerInformations(new WorkerInformation.WorkerType(jobInformation.getJobType().getValue()));
        logger.info("---------------------->>>WorkerInformations: " + workerInformations);


        if (workerInformations!=null ) {
            Optional<WorkerInformation> availableWorker = Optional.of(workerInformations)
                    .filter(worker -> worker.getWorkerStatus().getValue() == WorkerInformation.Status.OPEN);
            if (availableWorker.isEmpty()) {
                System.out.println("No worker found for type " + command.getJobId());
                throw new NoWorkerAvailableError();
            }
            // Retrieve from worker pool
            System.out.println("Retrieving worker from workerpool with type: " + command.getJobId());
            WorkerInformation workerInformation = availableWorker.get();
            //System.out.println("Assigning job " + jobInformation.getJobId() + " to worker " + workerInformation.getWorkerId());

            sendJobAssignedEventPort.sendJobAssignedEvent(jobInformation.getJobId(), workerInformation.getWorkerId());
            System.out.println("Executing job from " + jobInformation.getOriginalJobUri());
            executeWorkerPort.executeWorker(workerInformation.getWorkerId(), jobInformation.getJobId(), jobInformation.getInputData(), jobInformation.getOriginalJobUri());
        } else {
            // LAUNCH AUCTION
            // assignment pending
            logger.info("No worker found for type " + command.getJobId() + ", sending task to auction house");
            int deadline = (int) Instant.now().getEpochSecond() + 30000;
            // Create the original Job Uri
            String originalJObUri = auctionHouseBaseUri + "jobs/" + jobInformation.getJobId().getValue();

            // from here
            LaunchAuctionCommand launchAuctionCommand = new LaunchAuctionCommand(
                    originalJObUri,
                    jobInformation.getJobType().getValue(),
                    deadline,
                    "OPEN");
            launchAuctionUseCase.launchAuction(launchAuctionCommand);
        }


    }
}