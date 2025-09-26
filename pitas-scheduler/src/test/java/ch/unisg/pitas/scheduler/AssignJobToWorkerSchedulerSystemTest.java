//package ch.unisg.pitas.scheduler;
//
//import ch.unisg.pitas.scheduler.application.port.in.AssignJobToWorkerCommand;
//import ch.unisg.pitas.scheduler.application.port.out.LaunchAuctionCommand;
//import ch.unisg.pitas.scheduler.domain.JobInformation;
//import ch.unisg.pitas.scheduler.domain.Scheduler;
//import org.json.JSONException;
//import org.json.JSONObject;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.client.TestRestTemplate;
//import org.springframework.http.*;
//import org.springframework.web.util.UriComponentsBuilder;
//
//import java.net.URI;
//import java.net.URISyntaxException;
//import java.util.concurrent.TimeUnit;
//import static org.mockito.Mockito.mock; // Correct static import
////import static jdk.internal.org.objectweb.asm.util.CheckClassAdapter.verify;
//import static org.assertj.core.api.BDDAssertions.then;
//import static org.awaitility.Awaitility.await;
//import static org.junit.Assert.assertEquals;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//public class AssignJobToWorkerSchedulerSystemTest {
//
//    @Autowired
//    private TestRestTemplate restTemplate;
//
//    @Test
//    void testlaunchauctionhouse() throws JSONException {
//        String jobName = "scheduler-integration-test-job";
//        String jobType = "new2";
//        String inputData = "4+2-3";
//        String expectedOutputData = "4+2-3 = 3.0";
//        Integer maxCredits = 10;
//
//        ResponseEntity<Void> jobCreationResponse = addNewJob(jobName, jobType, inputData, maxCredits);
//        URI jobLocation = jobCreationResponse.getHeaders().getLocation();
//
//        // Assert that the job creation was successful
//        then(jobCreationResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        then(jobLocation).isNotNull();
//
//        ResponseEntity<String> response = restTemplate.getForEntity(
//                jobLocation,
//                String.class
//        );
//        System.out.println("URI OF JOB: " + jobLocation);
//        System.out.println("RESPONSE: " + response.getBody());
//// Extract the jobId from the jobLocation URI
//        String jobIdValue = jobLocation.getPath().substring(jobLocation.getPath().lastIndexOf('/') + 1);
//        JobInformation.JobId jobId = new JobInformation.JobId(jobIdValue);
//
//        // Step 3: Simulate the assignment process
//        // Assuming you have a method to trigger the assignment process
//        Scheduler scheduler = new Scheduler();
//        AssignJobToWorkerCommand command = new AssignJobToWorkerCommand(jobId);
//    }
//
//
//    @Test
//    void createJobAndVerifyScheduling() throws JSONException {
//        // Step 1: Create a new job by calling the pitas-jobs service
//        String jobName = "scheduler-integration-test-job";
//        String jobType = "calculator";
//        String inputData = "4+2-3";
//        String expectedOutputData = "4+2-3 = 3.0";
//        Integer maxCredits = 10;
//
//        ResponseEntity<Void> jobCreationResponse = addNewJob(jobName, jobType, inputData, maxCredits);
//        URI jobLocation = jobCreationResponse.getHeaders().getLocation();
//
//        // Assert that the job creation was successful
//        then(jobCreationResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        then(jobLocation).isNotNull();
//
//        // Step 2: Verify that the scheduler processes the job and updates its status
//        await().atMost(20, TimeUnit.SECONDS).until(() -> isJobExecutedWithCorrectOutput(jobLocation, expectedOutputData));
//
//        // Step 3: Final verification
//        then(isJobExecutedWithCorrectOutput(jobLocation, expectedOutputData)).isTrue();
//    }
//
//    // Helper method to create a job in the pitas-jobs service
//    private ResponseEntity<Void> addNewJob(String jobName, String jobType, String inputData, Integer maxCredits) throws JSONException {
//        HttpHeaders headers = new HttpHeaders();
//        headers.add("Content-Type", "application/job+json");
//
//        String jobPayload = new JSONObject()
//                .put("jobName", jobName)
//                .put("jobType", jobType)
//                .put("inputData", inputData)
//                .put("maxCredits", maxCredits)
//                .toString();
//
//        HttpEntity<String> request = new HttpEntity<>(jobPayload, headers);
//
//        return restTemplate.exchange(
//                "http://localhost:8081/jobs/",
//                HttpMethod.POST,
//                request,
//                Void.class
//        );
//    }
//
//    // Helper method to check if the job has been executed and if the outputData contains the correct calculation
//    private boolean isJobExecutedWithCorrectOutput(URI jobLocation, String expectedOutputData)  {
//        ResponseEntity<String> response = restTemplate.getForEntity(
//                jobLocation,
//                String.class
//        );
//
//        System.out.println("URI OF JOB: " + jobLocation);
//        System.out.println("RESPONSE: " + response.getBody());
//
//        if (response.getStatusCode() == HttpStatus.OK) {
//            try {
//                JSONObject jobJson = new JSONObject(response.getBody());
//
//
//                String jobStatus = jobJson.getString("jobStatus");
//                if (!jobStatus.equals("EXECUTED")) {
//                    System.out.println("Job status is not EXECUTED");
//                    return false;
//                }
//
//                String outputData = jobJson.getString("outputData");
//                System.out.println("OUTPUT DATA: " + outputData);
//                System.out.println("EXPECTED OUTPUT DATA: " + expectedOutputData);
//
//                return outputData.equals(expectedOutputData);
//
//            } catch (JSONException e) {
//                e.printStackTrace();
//                return false;
//            }
//        }
//
//        return false;
//    }
//}
