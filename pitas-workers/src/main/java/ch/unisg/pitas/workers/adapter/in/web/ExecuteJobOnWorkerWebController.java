package ch.unisg.pitas.workers.adapter.in.web;

import ch.unisg.pitas.workers.adapter.in.formats.ExecuteJobOnWorkerRequestDTO;
import ch.unisg.pitas.workers.application.port.in.ExecuteJobOnWorkerCommand;
import ch.unisg.pitas.workers.application.port.in.ExecuteJobOnWorkerUseCase;
import ch.unisg.pitas.workers.domain.JobExecutionData;
import ch.unisg.pitas.workers.domain.Worker.WorkerId;
import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ExecuteJobOnWorkerWebController {

    @Autowired
    private WorkerPool workerPool;

    private final ExecuteJobOnWorkerUseCase executeJobOnWorkerUseCase;

    // The uri has to have the auction house id
    @PostMapping(path = "/workers/{workerId}/execute")
    public ResponseEntity<Void> executeJobOnWorker(@PathVariable("workerId") String workerId, @RequestBody ExecuteJobOnWorkerRequestDTO executeJobOnWorkerRequest) {
        System.out.println("Job ID from ExecuteJobOnWorkerWebController: " + executeJobOnWorkerRequest.getJobId());
        System.out.println("URL from ExecuteJobOnWorkerWebController: " + executeJobOnWorkerRequest.getCallbackUrl());
        ExecuteJobOnWorkerCommand command =
                new ExecuteJobOnWorkerCommand(new WorkerId(workerId),
                        new JobExecutionData.JobId(executeJobOnWorkerRequest.getJobId()),
                        new JobExecutionData.InputData(executeJobOnWorkerRequest.getInput()),
                        new JobExecutionData.callbackUrl(executeJobOnWorkerRequest.getCallbackUrl()));
        System.out.println("Callback URL in ExecuteJobOnWorkerWebController: " + executeJobOnWorkerRequest.getCallbackUrl());

        try {
            executeJobOnWorkerUseCase.executeJobOnWorker(workerPool, command);
        } catch (WorkerNotFoundError e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }
}