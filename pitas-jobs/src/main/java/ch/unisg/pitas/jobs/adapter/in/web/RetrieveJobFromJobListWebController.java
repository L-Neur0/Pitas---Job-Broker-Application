package ch.unisg.pitas.jobs.adapter.in.web;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.application.port.in.RetrieveJobFromJobListQuery;
import ch.unisg.pitas.jobs.application.port.in.RetrieveJobFromJobListUseCase;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller that handles HTTP GET requests for retrieving jobs. This controller implements the
 * {@link RetrieveJobFromJobListUseCase} use case using the {@link RetrieveJobFromJobListQuery}
 * query.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveJobFromJobListWebController {

    @Autowired
    private JobList jobList;

    private final RetrieveJobFromJobListUseCase retrieveJobFromJobListUseCase;
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(RetrieveJobFromJobListWebController.class);

    /**
     * Retrieves a representation of job. Returns HTTP 200 OK if the request is successful. The body of the request
     * contains a JSON-based representation with the "application/job+json" media type defined for this
     * project. This custom media type allows to capture the semantics of our JSON representations for
     * jobs.
     *
     * @param jobId the local identifier of the requested job (extracted from the job's URI)
     * @return a representation of the job if the job exists
     */
    @GetMapping(path = "/jobs/{jobId}")
    public ResponseEntity<String> retrieveJobFromJobList(@PathVariable("jobId") String jobId) {
        System.out.println("Retrieving job with id: " + jobId);
        RetrieveJobFromJobListQuery query = new RetrieveJobFromJobListQuery(new Job.JobId(jobId));
        try {
            Job retrievedJob = retrieveJobFromJobListUseCase.retrieveJobFromJobList(jobList,query);
            if (retrievedJob.getOriginalJobUri() != null) {
                logger.info("OriginalJobUri is present: {}", retrievedJob.getOriginalJobUri().getValue());
            } else {
                logger.warn("OriginalJobUri is null for job: {}", jobId);
            }
            String jobRepresentation = JobJsonRepresentation.serialize(retrievedJob);

            // Add the content type as a response header
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, JobJsonRepresentation.MEDIA_TYPE);

            return new ResponseEntity<>(jobRepresentation, responseHeaders, HttpStatus.OK);
        } catch (JobNotFoundError te) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
