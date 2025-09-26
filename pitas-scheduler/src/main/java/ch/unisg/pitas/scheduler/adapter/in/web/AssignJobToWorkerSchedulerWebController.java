package ch.unisg.pitas.scheduler.adapter.in.web;

import ch.unisg.pitas.scheduler.domain.JobInformation;
import ch.unisg.pitas.scheduler.application.port.in.AssignJobToWorkerCommand;
import ch.unisg.pitas.scheduler.application.port.in.AssignJobToWorkerUseCase;
import ch.unisg.pitas.scheduler.domain.NoWorkerAvailableError;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AssignJobToWorkerSchedulerWebController {
private static final Logger logger = LoggerFactory.getLogger(AssignJobToWorkerSchedulerWebController.class);

    @Autowired
    private final Scheduler scheduler;

    private final AssignJobToWorkerUseCase assignJobToWorkerUseCase;

    @PostMapping(path = "/assign/job/{jobId}/")
    public ResponseEntity<Void> assignJobToWorker(
            @PathVariable("jobId") String jobId) {

        AssignJobToWorkerCommand command = new AssignJobToWorkerCommand(
                new JobInformation.JobId(jobId)
        );
        //logger.info("Job " + jobId + " assigned to worker.");


        try {
            assignJobToWorkerUseCase.assignJobToWorker(scheduler, command);
            System.out.println("Job " + jobId + " assigned to worker.");
            return ResponseEntity.ok().build();
        } catch (NoWorkerAvailableError e) {
            System.out.println("No worker found for type " + jobId + ", cacthing e ");
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            System.out.println("Error assigning job to worker: " + e.getMessage());
            return ResponseEntity.status(503).build();
        }
    }
}