package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.JobInformation;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.JobListPort;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import java.net.URI;
import java.net.http.HttpRequest;

/*
    This class is responsible for adding a job to the job list. It sends an HTTP
    * POST request to the job list service in pitas job.
 */

@Component
public class JobListHttpAdapter implements JobListPort {

    private static final Logger LOGGER = LogManager.getLogger(JobListHttpAdapter.class);
    @Value("${pitas.jobs-baseuri}")
    private String uri;

    @Override
    public void addJobToJobList(JobInformation job) {
        try {
            System.out.println("result callback in JobListHttpAdapter : "+ job.getOriginalJobUri());
            String payload = new ObjectMapper().writeValueAsString(job);
            System.out.println("Adding job to the uri vyt payload: "+ uri + "jobs/");

            // Here i lose the jobUri for some reason
            System.out.println("Payload: "+ payload);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri+"jobs/"))
                .header("Content-Type", "application/job+json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201 || response.statusCode() == 200) {
                LOGGER.info("Successfully added job to job list: {}", job.getJobType());
            } else {
                LOGGER.error("Failed to add job to job list. Status: {}", response.statusCode());
                throw new RuntimeException("Failed to add job to job list");
            }
        } catch (Exception e) {
            LOGGER.error("Error adding job to job list: {}", job.getJobType());
            throw new RuntimeException("Error adding job to job list", e);
        }
    }
}
