package ch.unisg.pitas.workers.adapter.in.web;

import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolQuery;
import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolUseCase;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Controller that handles HTTP GET requests for retrieving jobs. This controller implements the
 * {@link RetrieveWorkersFromWorkerPoolUseCase} use case using the {@link RetrieveWorkersFromWorkerPoolQuery}
 * query.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveWorkersFromWorkerPoolWebController {

    @Autowired
    private WorkerPool workerPool;

    private final RetrieveWorkersFromWorkerPoolUseCase retrieveWorkersFromWorkerPoolUseCase;

    /**
     * Retrieves a representation of worker. Returns HTTP 200 OK if the request is successful. The body of the request
     * contains a JSON-based representation with the "application/worker+json" media type defined for this
     * project. This custom media type allows to capture the semantics of our JSON representations for
     * workers.
     *
     * @param workerType the worker type of the requested workers we need
     * @return a representation of the job if the job exists
     */
    @GetMapping(path = "/workers/{workerType}")
    public ResponseEntity<Worker> retrieveWorkerFromWorkerList(@PathVariable("workerType") String workerType) {
        RetrieveWorkersFromWorkerPoolQuery query = new RetrieveWorkersFromWorkerPoolQuery(new Worker.WorkerType(workerType));
        try {
            // used tobe a list
        Worker retrievedWorker = retrieveWorkersFromWorkerPoolUseCase.retrieveWorkersFromWorkerList(workerPool, query);
            return new ResponseEntity<>(retrievedWorker, HttpStatus.OK);
        } catch (WorkerNotFoundError e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
