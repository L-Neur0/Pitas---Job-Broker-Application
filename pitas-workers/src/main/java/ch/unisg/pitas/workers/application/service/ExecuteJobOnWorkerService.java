package ch.unisg.pitas.workers.application.service;


import ch.unisg.pitas.workers.application.port.in.ExecuteJobOnWorkerCommand;
import ch.unisg.pitas.workers.application.port.in.ExecuteJobOnWorkerUseCase;
import ch.unisg.pitas.workers.application.port.out.ExecuteJobOnWorkerPort;
import ch.unisg.pitas.workers.application.port.out.SendJobFinishedEventPort;
import ch.unisg.pitas.workers.application.port.out.DeliverResultToAuctionHousePort;
import ch.unisg.pitas.workers.application.port.out.SendJobStartedEventPort;
import ch.unisg.pitas.workers.domain.JobExecutionData;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service("ExecuteJobOnWorker")
public class ExecuteJobOnWorkerService implements ExecuteJobOnWorkerUseCase {

    private final SendJobStartedEventPort sendJobStartedEventPort;
    private final ExecuteJobOnWorkerPort executeJobOnWorkerPort;
    private final SendJobFinishedEventPort sendJobFinishedEventPort;
    private final DeliverResultToAuctionHousePort deliverResultToAuctionHousePort;


    @Override
    public void executeJobOnWorker(WorkerPool workerPool, ExecuteJobOnWorkerCommand command) throws WorkerNotFoundError {
        sendJobStartedEventPort.sendJobStartedEvent(command.getJobId());
        Worker worker = workerPool.retrieveWorkerById(command.getWorkerId());

        try {
            worker.setWorkerStatus(new Worker.WorkerStatus(Worker.Status.OCCUPIED));
            JobExecutionData.OutputData outputData = executeJobOnWorkerPort.executeJob(worker.getWorkerLocation(),
                    command.getJobId(),
                    command.getInputData(),
                    String.valueOf(command.getResultCallbackUrl()));

            System.out.println("Callback URL in ExecuteJobOnWorkerService: " + command.getResultCallbackUrl());
            // What type to get thus if working

            if (command.getResultCallbackUrl() != null && !command.getResultCallbackUrl().getValue().isEmpty()) {
                System.out.println(command.getResultCallbackUrl());
                System.out.println("External job executed on worker: " + command.getWorkerId().getValue());
                System.out.println("Output data: " + outputData.getValue());
                // External job: Deliver the result to the offering auction house
                // Firstly deliver the result to its own auction house, passing the result and the callback url to then send thropuh the auction house the notification of the result to the external offering auction hohuse
                System.out.println("Delivering result to auction house from /workers");
                //TODO: Better to give directly the ID not the uri.
                deliverResultToAuctionHouse(command.getResultCallbackUrl().getValue(), outputData);

            } else {
                // Internal job: Handle locally
                System.out.println("Internal job executed on worker: " + command.getWorkerId().getValue());
                System.out.println("Output data: " + outputData.getValue());
            }
            sendJobFinishedEventPort.sendJobFinishedEvent(command.getJobId(), outputData);
        } finally {
            worker.setWorkerStatus(new Worker.WorkerStatus(Worker.Status.OPEN));
        }

    }
    private void deliverResultToAuctionHouse(String resultCallbackUrl, JobExecutionData.OutputData outputData) {
        // Delegate to out port
        // The Uri should have in the auction Id
        deliverResultToAuctionHousePort.deliverResult(resultCallbackUrl, outputData);
    }

}
