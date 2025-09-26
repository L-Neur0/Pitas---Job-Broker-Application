// File: pitas-scheduler/src/main/java/ch/unisg/pitas/scheduler/adapter/out/web/ExecuteWorkerWebAdapter.java
package ch.unisg.pitas.scheduler.adapter.out.web;

import ch.unisg.pitas.scheduler.adapter.out.formatter.ExecuteJobOnWorkerRequestDTO;
import ch.unisg.pitas.scheduler.application.port.out.ExecuteWorkerPort;
import ch.unisg.pitas.scheduler.domain.JobInformation;
import ch.unisg.pitas.scheduler.domain.WorkerInformation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class ExecuteWorkerWebAdapter implements ExecuteWorkerPort {

    @Value("${pitas.workers-baseuri}")
    private String workersBaseUri;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = Logger.getLogger(ExecuteWorkerWebAdapter.class.getName());

    @Override
    public void executeWorker(WorkerInformation.WorkerId workerId, JobInformation.JobId jobId, JobInformation.InputData inputData, JobInformation.OriginalJobUri callbackUrl) {
        String inputDataValue = (inputData != null) ? inputData.getValue() : "";
        String callbackUrlValue = (callbackUrl != null && callbackUrl.getValue() != null) ? callbackUrl.getValue() : ""; // Use empty string if null

        ExecuteJobOnWorkerRequestDTO requestDTO = new ExecuteJobOnWorkerRequestDTO(jobId.getValue(), inputDataValue, callbackUrlValue);
        String jsonBody = null;
        try {
            jsonBody = objectMapper.writeValueAsString(requestDTO);
            System.out.println("JSON Body in scheduler when assigning to worker: " + jsonBody);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        String url = workersBaseUri + "workers/" + workerId.getValue() + "/execute";
        logger.log(Level.INFO, "Sending POST request to URL: {0}", url);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.log(Level.INFO, "Response status code: {0}", response.statusCode());
            logger.log(Level.INFO, "Response body: {0}", response.body());
        } catch (IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Error sending POST request", e);
        }
    }
}