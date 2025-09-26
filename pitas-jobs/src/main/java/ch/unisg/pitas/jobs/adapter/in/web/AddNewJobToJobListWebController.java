package ch.unisg.pitas.jobs.adapter.in.web;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListCommand;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListUseCase;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.ConstraintViolationException;

/**
 * Controller that handles HTTP requests for creating new jobs. This controller implements the
 * {@link AddNewJobToJobListUseCase} use case using the {@link AddNewJobToJobListCommand}.
 *
 * A new job is created via an HTTP POST request to the /jobs/ endpoint.
 *
 * If the request is successful, the controller returns an HTTP 201 Created status code a Location header field that
 * points to the URI of the created job.
 */

@RestController
@RequiredArgsConstructor
public class AddNewJobToJobListWebController {

    //Instead of explicitly adding an ingoing port here, we are directly referencing the use case to reduce redundancy.
    @Autowired
    private final AddNewJobToJobListUseCase addNewJobToJobListUseCase;

    // Used to retrieve properties from application.properties
    @Autowired
    private Environment environment;

    @Autowired
    private JobList jobList;

    @PostMapping(path = "/jobs/", consumes = {JobJsonRepresentation.MEDIA_TYPE})
    public ResponseEntity<Void> addNewJobJobToJobList(@RequestBody JobJsonRepresentation payload) {
        try {
            Job.JobName jobName = new Job.JobName(payload.getJobName());
            Job.JobType jobType = new Job.JobType(payload.getJobType());
            Job.MaxCredits maxCredits = new Job.MaxCredits(payload.getMaxCredits());

            // If the created job is a delegated job, the representation contains a URI reference
            // to the original job
            Job.OriginalJobUri originalJobUri =
                (payload.getOriginalJobUri() == null) ? null : new Job.OriginalJobUri(payload.getOriginalJobUri());
            System.out.println("Job passed to add has Original Job URI: "+originalJobUri);

            // When creating a job, the job's representation may include optional input data
            Job.InputData jobInputData =
                (payload.getInputData() == null) ? null : new Job.InputData(payload.getInputData());

            AddNewJobToJobListCommand command = new AddNewJobToJobListCommand(jobName, originalJobUri,
                jobType, maxCredits, jobInputData);

            String jobId = addNewJobToJobListUseCase.addNewJobToJobList(jobList,command);

            HttpHeaders responseHeaders = new HttpHeaders();
            // Construct and advertise the URI of the newly created job; we retrieve the base URI
            // from the application.properties file
            responseHeaders.add(HttpHeaders.LOCATION, environment.getProperty("baseuri")
                + "jobs/" + jobId);

            // We do not send a body here since we only executed a command to create a new job and not to retrieve it,
            // which corresponds to the command-query-separation.
            // https://blog.ploeh.dk/2014/08/11/cqs-versus-server-generated-ids/
            return new ResponseEntity<>(responseHeaders, HttpStatus.CREATED);
        } catch (ConstraintViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

}
