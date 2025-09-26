package ch.unisg.pitas.jobs;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.application.port.out.AddJobPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.*;

import java.net.URI;

import static org.assertj.core.api.BDDAssertions.then;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AddNewJobToJobListSystemTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private Environment environment;

    @Autowired
    private JobList jobList;

    @Test
    void addNewJobToJobList() throws JSONException {

        Job.JobName jobName = new Job.JobName("system-integration-test-job");
        Job.JobType jobType = new Job.JobType("system-integration-test-type");
        Job.MaxCredits maxCredits = new Job.MaxCredits(10);

        ResponseEntity response = whenAddNewJobToEmptyList(jobName, jobType, maxCredits);

        URI location = response.getHeaders().getLocation();

        then(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        then(response.getBody() == null);
        then(location.toString()).isNotEmpty();
        then(location.toString()).contains(environment.getProperty("baseuri"));
        then(jobList.getListOfJobs().getValue()).hasSize(1);

    }

    private ResponseEntity whenAddNewJobToEmptyList(
        Job.JobName jobName,
        Job.JobType jobType, Job.MaxCredits maxCredits) throws JSONException {

            jobList.getListOfJobs().getValue().clear();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Type", JobJsonRepresentation.MEDIA_TYPE);

            String jsonPayLoad = new JSONObject()
                .put("jobName", jobName.getValue() )
                .put("jobType", jobType.getValue())
                .put("maxCredits", maxCredits.getValue())
                .toString();

            HttpEntity<String> request = new HttpEntity<>(jsonPayLoad,headers);

            return restTemplate.exchange(
                "/jobs/",
                HttpMethod.POST,
                request,
                Object.class
            );

    }

}
