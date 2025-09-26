package ch.unisg.pitas.worker.weather;

import ch.unisg.pitas.worker.weather.domain.JobRequest;
import ch.unisg.pitas.worker.weather.domain.JobResult;
import ch.unisg.pitas.worker.weather.domain.RegisterWorkerRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@Service
@RestController
public class WeatherWorkerService {

    @Value("${pitas.workers-baseuri}")
    private String workerPoolUrl;

    @Value("${baseuri}")
    private String workerBaseUri;

    private static final int MAX_RETRIES = 5;
    private static final int RETRY_DELAY_MS = 15000; // 15 seconds

    @EventListener(ContextRefreshedEvent.class)
    public void registerWorker() {
        RestTemplate restTemplate = new RestTemplate();
        RegisterWorkerRequestDTO request = new RegisterWorkerRequestDTO();
        request.setType("weather");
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
    public ResponseEntity<JobResult> runJob(@RequestBody JobRequest jobRequest) {
        RestTemplate restTemplate = new RestTemplate();
        String url = String.format("https://wttr.in/%s?format=3", jobRequest.getInputData());

        String weatherData;
        try {
            weatherData = restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            weatherData = "Unable to fetch weather data";
        }

        JobResult jobResult = new JobResult(jobRequest.getJobId(), weatherData);
        return new ResponseEntity<>(jobResult, HttpStatus.OK);
    }
}