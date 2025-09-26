package ch.unisg.pitas.jobs.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class JobListTest {

    @Test
    void addNewJobToJobListSuccess() {
        JobList jobList = new JobList();
        Job newJob = jobList.addNewJobWithNameAndTypeAndMaxCredits(new Job.JobName("My-Test-Job"),
            new Job.JobType("My-Test-Type"), new Job.MaxCredits(10));

        assertThat(newJob.getJobName().getValue()).isEqualTo("My-Test-Job");
        assertThat(newJob.getMaxCredits().getValue()).isEqualTo(10);
        assertThat(jobList.getListOfJobs().getValue()).hasSize(1);
        assertThat(jobList.getListOfJobs().getValue().get(0)).isEqualTo(newJob);
    }

    @Test
    void retrieveJobSuccess() {
        JobList jobList = new JobList();
        Job newJob = jobList.addNewJobWithNameAndTypeAndMaxCredits(new Job.JobName("My-Test-Job2"),
            new Job.JobType("My-Test-Type2"), new Job.MaxCredits(10));

        Job retrievedJob = null;
        try {
            retrievedJob = jobList.retrieveJobById(newJob.getJobId());
        } catch (JobNotFoundError e) {
            throw new RuntimeException(e);
        }

        assertThat(retrievedJob).isEqualTo(newJob);

    }

    @Test
    void retrieveJobFailure() {
        JobList jobList = new JobList();
        Job newJob = jobList.addNewJobWithNameAndTypeAndMaxCredits(new Job.JobName("My-Test-Job3"),
            new Job.JobType("My-Test-Type3"), new Job.MaxCredits(25));

        Job.JobId fakeId = new Job.JobId("fake-id");

        JobNotFoundError thrown = Assertions.assertThrows(JobNotFoundError.class, () -> {
                jobList.retrieveJobById(fakeId);
            });


    }
}
