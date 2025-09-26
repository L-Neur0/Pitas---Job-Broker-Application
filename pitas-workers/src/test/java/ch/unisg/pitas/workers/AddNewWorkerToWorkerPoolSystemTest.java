package ch.unisg.pitas.workers;

import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.WorkerPool;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.*;

import java.net.URI;

import static org.assertj.core.api.BDDAssertions.then;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AddNewWorkerToWorkerPoolSystemTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private WorkerPool workerPool;

    @Test
    void testRegisterWorker() throws JSONException {

        Worker.WorkerType workerType = new Worker.WorkerType("calculator");
        Worker.WorkerLocation workerLocation = new Worker.WorkerLocation("http://localhost:8085/");

        ResponseEntity response = whenAddNewWorkerToEmptyPool(workerType, workerLocation);


        then(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        then(response.getBody() == null);
        then(workerPool.getListOfWorkers().getValue()).hasSize(1);
    }

    private ResponseEntity whenAddNewWorkerToEmptyPool(
            Worker.WorkerType workerType,
            Worker.WorkerLocation workerLocation) throws JSONException {

        // Clear the current workers in the pool for a clean test
        workerPool.getListOfWorkers().getValue().clear();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");

        // Build the JSON payload for the worker
        String jsonPayLoad = new JSONObject()
                .put("type", workerType.getValue())
                .put("location", workerLocation.getValue())
                .toString();

        HttpEntity<String> request = new HttpEntity<>(jsonPayLoad, headers);

        return restTemplate.exchange(
                "/workers/register",
                HttpMethod.POST,
                request,
                Object.class
        );
    }
}
