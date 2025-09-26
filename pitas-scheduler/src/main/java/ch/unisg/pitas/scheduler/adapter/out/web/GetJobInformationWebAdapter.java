package ch.unisg.pitas.scheduler.adapter.out.web;

import ch.unisg.pitas.scheduler.application.port.out.GetJobInformationPort;
import ch.unisg.pitas.scheduler.domain.JobInformation;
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
public class GetJobInformationWebAdapter implements GetJobInformationPort {

    @Value("${pitas.jobs-baseuri}")
    private String jobsBaseUri;

    private static final Logger logger = Logger.getLogger(GetJobInformationWebAdapter.class.getName());

    @Override
    public JobInformation getJobInformation(JobInformation.JobId jobId) {
        String url = jobsBaseUri + "jobs/" + jobId.getValue();
        logger.log(Level.INFO, "Sending GET request to URL: {0}", url);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.log(Level.INFO, "Response status code: {0}", response.statusCode());
            logger.log(Level.INFO, "Response body: {0}", response.body());

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.body(), JobInformation.class);

        } catch (IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Error sending GET request", e);
            return null;
        }
    }
}