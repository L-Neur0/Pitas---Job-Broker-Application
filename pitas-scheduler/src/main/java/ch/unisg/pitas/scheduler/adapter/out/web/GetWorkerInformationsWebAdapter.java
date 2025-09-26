package ch.unisg.pitas.scheduler.adapter.out.web;

import ch.unisg.pitas.scheduler.application.port.out.GetWorkerInformationsPort;
import ch.unisg.pitas.scheduler.domain.WorkerInformation;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class GetWorkerInformationsWebAdapter implements GetWorkerInformationsPort {

    @Value("${pitas.workers-baseuri}")
    private String workersBaseUri;

    private static final Logger logger = Logger.getLogger(GetWorkerInformationsPort.class.getName());

    /*
    Method that calls retrieve workers list from the worker pool.
     */
    @Override
    public WorkerInformation getWorkerInformations(WorkerInformation.WorkerType type) {
        String url = workersBaseUri + "workers/" + type.getValue();
        logger.log(Level.INFO, "Sending GET request to URL: {0}", url);
        logger.log(Level.INFO, "Configured workersBaseUri: {0}", workersBaseUri);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            logger.log(Level.INFO, "Response status code: {0}", response.statusCode());
            logger.log(Level.INFO, "Response body: {0}", response.body());
            if (response.statusCode() == 200) {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.body(), new TypeReference<WorkerInformation>() {});
            } else {
                logger.log(Level.WARNING, "No worker found for type: {0}, Response: {1}", new Object[]{type.getValue(), response.body()});
                return null;
            }

        } catch (IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Error sending GET request", e);
            return null;
        }
    }
}