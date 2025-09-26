package ch.unisg.pitas.jobs.adapter.in.web;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.adapter.out.persistence.mongodb.JobRepository;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListCommand;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListUseCase;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.eq;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = AddNewJobToJobListWebController.class)
public class AddNewJobToJobListWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddNewJobToJobListUseCase addNewJobToJobListUseCase;

    @MockBean
    JobRepository jobRepository;

    @MockBean
    private JobList jobList;

    @Test
    void testAddNewJobToJobList() throws Exception {

        String jobName = "test-request";
        String originalJobUri = "test-request-original-job-uri";
        String jobType = "test-request-type";
        Integer maxCredits = 10;
        String jsonPayLoad = new JSONObject()
            .put("jobName", jobName)
            .put("jobType", jobType)
            .put("originalJobUri", originalJobUri)
            .put("maxCredits", maxCredits)
            .toString();

        Job jobStub = Job.createJobWithNameAndTypeAndMaxCredits(new Job.JobName(jobName),
            new Job.JobType(jobType), new Job.MaxCredits(maxCredits));

        AddNewJobToJobListCommand addNewJobToJobListCommand = new AddNewJobToJobListCommand(
            new Job.JobName(jobName), new Job.OriginalJobUri(originalJobUri), new Job.JobType(jobType), new Job.MaxCredits(maxCredits), null
        );

        Mockito.when(addNewJobToJobListUseCase.addNewJobToJobList(eq(jobList), eq(addNewJobToJobListCommand)))
            .thenReturn(jobStub.getJobId().getValue());

        mockMvc.perform(post("/jobs/")
                .contentType(JobJsonRepresentation.MEDIA_TYPE)
                .content(jsonPayLoad))
            .andExpect(status().isCreated());

        then(addNewJobToJobListUseCase).should()
            .addNewJobToJobList(eq(jobList), eq(new AddNewJobToJobListCommand(
                new Job.JobName(jobName), new Job.OriginalJobUri(originalJobUri), new Job.JobType(jobType), new Job.MaxCredits(maxCredits), null)
            ));
    }

}
