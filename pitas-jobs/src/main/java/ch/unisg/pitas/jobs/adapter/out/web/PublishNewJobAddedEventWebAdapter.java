package ch.unisg.pitas.jobs.adapter.out.web;

import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEvent;
import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEventPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
@Primary
public class PublishNewJobAddedEventWebAdapter implements NewJobAddedEventPort {

    @Autowired
    private Environment environment;

    @Value("${pitas.scheduler-baseuri}")
    private String server;

    private static final Logger logger = Logger.getLogger(PublishNewJobAddedEventWebAdapter.class.getName());

    @Override
    public void publishNewJobAddedEvent(NewJobAddedEvent event) {
        logger.log(Level.INFO, "Publishing new job added event: {0}", event.jobId.getValue());
        String url = server + "assign/job/" + event.jobId.getValue() + "/";
        logger.log(Level.INFO, "Sending POST request to URL: {0}", url);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.noBody())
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
