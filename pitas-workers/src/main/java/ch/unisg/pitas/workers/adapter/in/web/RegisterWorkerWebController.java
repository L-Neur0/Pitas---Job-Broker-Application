package ch.unisg.pitas.workers.adapter.in.web;

import ch.unisg.pitas.workers.adapter.in.formats.RegisterWorkerRequestDTO;
import ch.unisg.pitas.workers.application.port.in.RegisterWorkerCommand;
import ch.unisg.pitas.workers.application.port.in.RegisterWorkerUseCase;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.Worker.WorkerLocation;
import ch.unisg.pitas.workers.domain.Worker.WorkerType;
import ch.unisg.pitas.workers.domain.WorkerPool;
import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.HystrixCommandGroupKey;
import com.netflix.hystrix.HystrixCommandProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class RegisterWorkerWebController {

    @Autowired
    private WorkerPool workerPool;

    @Autowired
    private final RegisterWorkerUseCase registerWorkerUseCase;

    @PostMapping(path = "/workers/register")
    public ResponseEntity<Void> registerWorker(@RequestBody RegisterWorkerRequestDTO request) {
        RegisterWorkerCommand command = new RegisterWorkerCommand(
                new Worker.WorkerType(request.getType()),
                new Worker.WorkerLocation(request.getLocation())
        );

        // Use a Hystrix command to wrap the logic and handle potential errors
        HystrixCommand<ResponseEntity<Void>> commandWithCircuitBreaker = new HystrixCommand<ResponseEntity<Void>>(
                HystrixCommand.Setter.withGroupKey(HystrixCommandGroupKey.Factory.asKey("RegisterWorker"))
                        .andCommandPropertiesDefaults(HystrixCommandProperties.Setter()
                                .withExecutionTimeoutInMilliseconds(1000)) // Set the timeout for 1000ms
        ) {
            @Override
            protected ResponseEntity<Void> run() throws Exception {
                try {
                    registerWorkerUseCase.registerWorker(workerPool, command);
                    return new ResponseEntity<>(HttpStatus.CREATED);
                } catch (Exception e) {
                    return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
                }
            }

            @Override
            protected ResponseEntity<Void> getFallback() {
                // Define a fallback behavior in case of timeout or other failures
                return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
            }
        };

        // Execute the Hystrix command
        return commandWithCircuitBreaker.execute();
    }
}