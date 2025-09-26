package ch.unisg.pitas.jobs.adapter.out.persistence.mongodb;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureDataMongo
@Import({JobPersistenceAdapter.class, JobMapper.class})
public class JobPersistenceAdapterTest {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobPersistenceAdapter adapterUnderTest;

    @Test
    void addsNewJob() {

        String testJobId = UUID.randomUUID().toString();
        String testJobName = "adds-persistence-job-name";
        String testJobOriginalUri = null;
        String testJobType = "adds-persistence-job-type";
        String testJobInput = "bla";
        String testJobOutput = "blub";
        String testJobStatus = Job.Status.OPEN.toString();
        String testJobServiceProvider = null;
        String testJobListName = "tapas-jobs-tutors";

        Job testJob = new Job(
            new Job.JobId(testJobId),
                new Job.JobName(testJobName),
                new Job.OriginalJobUri(testJobOriginalUri),
                new Job.JobType(testJobType),
                new Job.InputData(testJobInput),
                new Job.OutputData(testJobOutput),
                new Job.JobStatus(Job.Status.valueOf(testJobStatus)),
                new Job.ServiceProvider(testJobServiceProvider),
                new Job.MaxCredits(25)
            );
        adapterUnderTest.addJob(testJob);

        MongoJobDocument retrievedDoc = jobRepository.findByJobId(testJobId,testJobListName);

        assertThat(retrievedDoc.jobId).isEqualTo(testJobId);
        assertThat(retrievedDoc.jobName).isEqualTo(testJobName);
        assertThat(retrievedDoc.jobListName).isEqualTo(testJobListName);

    }

    @Test
    void retrievesJob() {

        String testJobId = UUID.randomUUID().toString();
        String testJobName = "reads-persistence-job-name";
        String testJobOriginalUri = null;
        String testJobType = "reads-persistence-job-type";
        String testJobInput = null;
        String testJobOutput = null;
        String testJobStatus = Job.Status.OPEN.toString();
        String testJobServiceProvider = null;
        String testJobListName = "tapas-jobs-tutors";
        int testJobMaxCredits = 25;

        MongoJobDocument mongoJob = new MongoJobDocument(testJobId, testJobName, testJobOriginalUri,
            testJobType, testJobInput, testJobOutput, testJobStatus, testJobServiceProvider, testJobListName, testJobMaxCredits);
        jobRepository.insert(mongoJob);

        try {
        Job retrievedJob = adapterUnderTest.loadJob(new Job.JobId(testJobId),
            new JobList.JobListName(testJobListName));
            assertThat(retrievedJob.getJobName().getValue()).isEqualTo(testJobName);
            assertThat(retrievedJob.getJobId().getValue()).isEqualTo(testJobId);
            assertThat(retrievedJob.getJobStatus().getValue()).isEqualTo(Job.Status.valueOf(testJobStatus));
            assertThat(retrievedJob.getMaxCredits().getValue()).isEqualTo(testJobMaxCredits);
        } catch (JobNotFoundError e) {
           System.out.println(e);
        }
    }

}
