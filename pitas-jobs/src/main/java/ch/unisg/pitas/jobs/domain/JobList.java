package ch.unisg.pitas.jobs.domain;

import lombok.Getter;
import lombok.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;


@Component
@Getter
public class JobList {

    @Getter
    private final JobListName jobListName;

    @Getter
    private final ListOfJobs listOfJobs;

    public JobList() {
        this.jobListName = new JobListName("pitas-jobs-tutors");
        this.listOfJobs = new ListOfJobs(new LinkedList<>());
    }

    //Only the aggregate root is allowed to create new jobs and add them to the job list.
    //Note: Here we could add some sophisticated invariants/business rules that the aggregate root checks
    public Job addNewJobWithNameAndTypeAndMaxCredits(Job.JobName name, Job.JobType type, Job.MaxCredits maxCredits) {
        Job newJob = Job.createJobWithNameAndTypeAndMaxCredits(name, type, maxCredits);
        this.addNewJobToList(newJob);

        return newJob;
    }

    public Job addNewJobWithNameAndTypeAndMaxCreditsAndInput(Job.JobName name, Job.JobType type, Job.MaxCredits maxCredits, Job.InputData input) {
        Job newJob = Job.createJobWithNameAndTypeAndMaxCreditsAndInput(name, type, maxCredits, input);
        this.addNewJobToList(newJob);

        return newJob;
    }

    public boolean addExistingJobToJobList(Job existingJob) {
        listOfJobs.value.add(existingJob);
        return true;
    }

    private void addNewJobToList(Job newJob) {
        //Here we would also publish a domain event to other entities in the core interested in this event.
        //However, we skip this here as it makes the core even more complex (e.g., we have to implement a light-weight
        //domain event publisher and subscribers (see "Implementing Domain-Driven Design by V. Vernon, pp. 296ff).
        listOfJobs.value.add(newJob);
        //This is a simple debug message to see that the job list is growing with each new request
        System.out.println("Number of jobs: " + listOfJobs.value.size());
    }

    public Job retrieveJobById(Job.JobId id)
        throws JobNotFoundError {

        for (Job job : listOfJobs.value) {
            if (job.getJobId().getValue().equalsIgnoreCase(id.getValue())) {
                return job;
            }
        }
        throw new JobNotFoundError();
    }

    public boolean changeJobStatusToAssigned(Job.JobId id, Job.ServiceProvider serviceProvider)
            throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.ASSIGNED), serviceProvider, null);
    }

    public boolean changeJobStatusToRunning(Job.JobId id, Job.ServiceProvider serviceProvider)
            throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.RUNNING), serviceProvider, null);
    }

    public boolean changeJobStatusToExecuted(Job.JobId id, Job.ServiceProvider serviceProvider,
                                              Job.OutputData outputData) throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.EXECUTED), serviceProvider, outputData);
    }

    private boolean changeJobStatus(Job.JobId id, Job.JobStatus status, Job.ServiceProvider serviceProvider,
                                     Job.OutputData outputData) throws JobNotFoundError {
        Job job = retrieveJobById(id);
        job.setJobStatus(status);
        job.setOutputData(outputData);

        if (serviceProvider != null) {
            job.setServiceProvider(serviceProvider);
        }

        return true;
    }

    @Value
    public static class JobListName {
        private String value;
    }

    @Value
    public static class ListOfJobs {
        private List<Job> value;
    }
}
