package ch.unisg.pitas.worker.robot.application.service;

import ch.unisg.ics.interactions.wot.td.ThingDescription;
import ch.unisg.ics.interactions.wot.td.affordances.Form;
import ch.unisg.ics.interactions.wot.td.affordances.PropertyAffordance;
import ch.unisg.ics.interactions.wot.td.clients.TDCoapRequest;
import ch.unisg.ics.interactions.wot.td.clients.TDCoapResponse;

import ch.unisg.ics.interactions.wot.td.vocabularies.TD;
import ch.unisg.pitas.worker.robot.domain.JobResult;
import ch.unisg.pitas.worker.robot.domain.RegisterWorkerRequestDTO;

import org.eclipse.californium.core.coap.OptionNumberRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.HttpRequestHandlerAdapter;
import org.eclipse.californium.elements.config.Configuration;

import java.util.*;

// Improve
@Service
@RestController
public class MiroWorkerService {
    private static final Configuration COAP_CONFIGURATION;

    static {
        COAP_CONFIGURATION = Configuration.createStandardWithoutFile();
    }

    @Value("${pitas.workers-baseuri}")
    private String workerPoolUrl;

    @Value("${baseuri}")
    private String workerBaseUri;

    private static final int MAX_RETRIES = 5;
    private static final int RETRY_DELAY_MS = 15000; // 15 seconds

    public MiroWorkerService(HttpRequestHandlerAdapter httpRequestHandlerAdapter) {
    }

    @EventListener(ContextRefreshedEvent.class)
    public void registerWorker() {
        RestTemplate restTemplate = new RestTemplate();
        RegisterWorkerRequestDTO request = new RegisterWorkerRequestDTO();
        request.setType("mirocard");
        request.setLocation(workerBaseUri);

        int attempt = 0;
        boolean registered = false;

        while (attempt < MAX_RETRIES && !registered) {
            try {
                ResponseEntity<Void> response = restTemplate.postForEntity(workerPoolUrl + "/workers/register", request, Void.class);
                if (response.getStatusCode() == HttpStatus.CREATED) {
                    System.out.println("Worker registered successfully.");
                    registered = true;
                } else {
                    System.out.println("Failed to register worker. Status code: " + response.getStatusCode());
                }
            } catch (Exception e) {
                System.out.println("Exception occurred while registering worker: " + e.getMessage());
            }

            if (!registered) {
                attempt++;
                try {
                    Thread.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Retry interrupted.");
                    break;
                }
            }
        }
        if (!registered) {
            System.out.println("Failed to register worker after " + MAX_RETRIES + " attempts.");
        }
    }
    @PostMapping("/runjob")
    public ResponseEntity<JobResult> runJob() {
        WorkerMirocardUriQueryService service = new WorkerMirocardUriQueryService();
        String result;
        try {
            ThingDescription mirocardTD = service.searchTD();
            result = getHumidity(mirocardTD);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        JobResult jobResult = new JobResult("", result);
        return new ResponseEntity<>(jobResult, HttpStatus.OK);
    }

    // TODO: We deicided to have the GET fixed for humidity, we can change it to have an input value in order to choose between temperature and humidity.
    public String getHumidity(ThingDescription td) {

        try {
            Optional<PropertyAffordance> humidity = td.getPropertyByName("humidity");

            if (humidity.isPresent()) {
                Optional<Form> form = humidity.get().getFirstFormForOperationType(TD.readProperty);

                if(form.isPresent()) {
                    System.out.println("form: " + form.get().getTarget());
                    TDCoapRequest request = new TDCoapRequest(form.get(),TD.readProperty);
                    System.out.println("request: " + request.toString());
                    TDCoapResponse response = request.execute();

                    Optional<String> potentialPayload = response.getPayload();

                    if (potentialPayload.isPresent()) {
                        // got payload return value
                        String responsePayload = potentialPayload.get();
                        System.out.println("Humidity: " + responsePayload);
                        responsePayload = responsePayload.replaceAll("[^\\d.]", "");
                        return responsePayload;
                    }
                }
            }
        } catch (Exception e) {
            return null;
        }
        return "error ";
    }


}
