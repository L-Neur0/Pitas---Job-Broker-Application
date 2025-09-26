# Chaos Monkey for Spring Testing Documentation

## 1. Introduction
This document outlines the results of chaos testing conducted on a microservice architecture using **Chaos Monkey for Spring Boot**. The objective of the tests was to simulate four different types of assaults (Latency, Exception, Memory, and Kill App) to assess the behavior and resilience of the services. The tests were conducted on the **Pitas Scheduler** and **Pitas Workers** services to observe how these systems respond to adverse conditions and if any improvements can be made.

Initially, chaos tests were configured using **chaostoolkit-spring** with experiment definitions in JSON format (see docs/exercise05/chaos-monkey) for the json-configuration. However, during this process, challenges arose with POST data handling in **chaostoolkit-spring**, and successful execution of the tests was not achieved. Also interpreting the output of the toolkit was not that clear.
Due to these issues, the tests were switched to a manual approach using a bash script (`run_chaosmonkey_tests.sh`), which allowed for successful execution of the chaos tests.

## 2. Configuration and Setup

- **Enabling Chaos Monkey**: Initial struggles were encountered while enabling **Chaos Monkey**. Simply adding the configuration to the `application.properties` file was not enough; the `chaos-monkey-spring-boot` dependency had to be added to the Maven `pom.xml` file. The application was also run with the profiles (`local-mongo,chaos-monkey`). This could be set in the IntelliJ run configuration.
- **Chaos Monkey Configuration**: The `application-local-mongo.properties` file was updated with the following Chaos Monkey configurations:

```properties
chaos.monkey.enabled=true
management.endpoint.chaosmonkey.enabled=true
management.endpoint.chaosmonkeyjmx.enabled=true
# include specific endpoints
management.endpoints.web.exposure.include=health,info,chaosmonkey
chaos.monkey.watcher.controller=true
chaos.monkey.watcher.restController=true
chaos.monkey.watcher.service=true
chaos.monkey.watcher.repository=true
chaos.monkey.watcher.component=true
```
- Database was started using the `docker-compose-local-mongo.yml` file.
- The services are started using IntelliJ run configurations with the profiles `local-mongo,chaos-monkey`.


## 3. Chaos Testing Approach

Chaos Monkey was enabled and disabled programmatically via a bash script. The script runs the following tests, each addressing a specific type of chaos assault:

- **Latency Assault**: Simulates network latency.
- **Exception Assault**: Forces the system to throw exceptions.
- **Memory Assault**: Fills memory to stress the system.
- **Kill App Assault**: Terminates the application abruptly.

Each test followed this process:
1. **Enabling Chaos Monkey**: Chaos Monkey is enabled on the targeted service.
2. **Configuring the Assault**: The assault configuration (latency, exception, etc.) is applied to the service.
3. **Running the Test**: The appropriate endpoint is invoked under the configured assault conditions.
4. **Disabling Chaos Monkey**: Chaos Monkey is disabled after the test is completed.

### Which Services Were Tested?
- **Pitas Scheduler** (`http://localhost:8082/`): The scheduler service was tested for latency and application kill assaults.
- **Pitas Workers** (`http://localhost:8083/): The workers service was tested for exception and memory assaults.

## 4. Test Results

### 4.1 Latency Assault on Scheduler

- **Configuration**: 
  - API Enpoint called: `http://localhost:8082/assign/job/`
  - Assault Latency Range: 3000ms to 5000ms
- **Service Behavior**: The scheduler showed increased latency but successfully handled job assignments during the test. The response times increased as expected, simulating real-world delays.
- **Result**: The service handled the latency with no critical errors. However, response times were visibly slower, which may affect user experience in real-time applications.

### 4.2 Exception Assault on Workers

- **Configuration**:
  - API Enpoint called: `http://localhost:8083/workers/{workerId}/execute`
  - Assault: Exceptions Active
- **Service Behavior**: The workers service threw a runtime exception as expected. The service caught and logged the exceptions, but execution failures were noted.
- **Result**: The system correctly simulated the failure. The logs showed the system raising `RuntimeException` through Chaos Monkey's exception assault. This test demonstrates the need for better handling of unexpected exceptions in production.

#### 4.3 Memory Assault on Workers

- **Configuration**:
  - API Enpoint called: `http://localhost:8083/workers/register`
  - Assault: Memory Consumption Active (10 seconds memory hold)
- **Service Behavior**: The workers service crashed with an `HTTP 500 Internal Server Error`. The memory consumption overwhelmed the service, preventing it from registering workers.
- **Result**: The service could not handle the memory pressure, leading to a crash. This highlights potential memory management issues, and improvements such as more efficient memory allocation or adding circuit breakers could mitigate this risk.

#### 4.4 Kill App Assault on Scheduler

- **Configuration**:
  - API Enpoint called: `http://localhost:8082/assign/job/`
  - Assault: Kill Application Active
- **Service Behavior**: The scheduler service was abruptly terminated as expected. The job assignments were interrupted, and the service had to restart.
- **Result**: The service was terminated as intended by Chaos Monkey. In a real-world scenario, such behavior could result in data loss or incomplete processes. To improve resilience, implementing a circuit breaker would allow for graceful degradation instead of a complete shutdown.

#### Output of the Bash Script
```bash
**** Running Latency Assault Test on Scheduler...****
Enabling Chaos Monkey on http://localhost:8082...
{"enabledAt":"2024-10-16T17:50:54.638+02:00","enabledFor":{"raw":"PT7M30.684S","formatted":"7 minutes 30 seconds"},"enabled":true}

Configuring Latency Assault on http://localhost:8082...
Assault config has changed

Running Latency Test on /assign/job/...


Disabling Chaos Monkey on http://localhost:8082...
{"disabledAt":"2024-10-16T17:58:48.949+02:00","enabledFor":{"raw":"PT7M54.311S","formatted":"7 minutes 54 seconds"},"enabled":false}



**** Running Exception Assault Test on Worker...****
Enabling Chaos Monkey on http://localhost:8083...
{"enabledAt":"2024-10-16T17:58:48.958+02:00","enabled":true}

Configuring Exception Assault on http://localhost:8083...
Assault config has changed

Running Exception Test on /execute/job...
{"timestamp":"2024-10-16T15:58:55.929+00:00","status":500,"error":"Internal Server Error","path":"/workers/aea4988d-38cc-475c-bf9d-d51d1acb3e74/execute"}

Disabling Chaos Monkey on http://localhost:8083...
{"disabledAt":"2024-10-16T17:58:55.953+02:00","enabledFor":{"raw":"PT6.995S","formatted":"6 seconds"},"enabled":false}



**** Running Memory Assault Test on Worker...****
Enabling Chaos Monkey on http://localhost:8083...
{"enabledAt":"2024-10-16T17:58:55.963+02:00","enabled":true}

Configuring Memory Assault on http://localhost:8083...
Assault config has changed

Running Memory Test on /register/worker...
{"timestamp":"2024-10-16T15:59:15.798+00:00","status":500,"error":"Internal Server Error","path":"/workers/register"}

Disabling Chaos Monkey on http://localhost:8083...
{"disabledAt":"2024-10-16T17:59:15.821+02:00","enabledFor":{"raw":"PT19.858S","formatted":"19 seconds"},"enabled":false}



**** Running Kill App Assault Test on Scheduler...****
Enabling Chaos Monkey on http://localhost:8082...
{"enabledAt":"2024-10-16T17:59:15.832+02:00","enabled":true}

Configuring Kill App Assault on http://localhost:8082...
Assault config has changed

Running Kill App Test on /assign/job/...


Disabling Chaos Monkey on http://localhost:8082...
{"disabledAt":"2024-10-16T17:59:40.202+02:00","enabledFor":{"raw":"PT24.37S","formatted":"24 seconds"},"enabled":false}

```

## 5. Comparisons with Circuit Breaker

During our chaos testing, the need for a circuit breaker became apparent when services were subjected to high levels of stress, particularly during latency and memory assaults. By adding a circuit breaker, such as **Hystrix**, we can prevent failures that could otherwise result in degraded service performance or complete service crashes.

For this comparison, we implemented a circuit breaker using **Hystrix** in the `AssignJobToWorkerSchedulerWebController`. The circuit breaker was configured to fail gracefully if the service response time exceeded a 1500-miliseconds threshold, returning a **503 Service Unavailable** status code. 

### Latency Assault Test with Circuit Breaker

We re-ran the **Latency Assault** test on the **Scheduler** service with Chaos Monkey injecting latencies between 3 to 15 seconds, while the circuit breaker was enabled.

1. Added the following properties to the `application-local-mongo.properties` file of the `pitas-scheduler`-Service:
```properties
chaos.monkey.assaults.latencyActive=true
chaos.monkey.assaults.latencyRangeStart=3000
chaos.monkey.assaults.latencyRangeEnd=15000
```
2. Restarted the `pitas-scheduler` service to apply the changes in the code and configuration.

3. **Test Execution**:
Send following POST request using Postman to the `pitas-scheduler` service:
```http
POST http://localhost:8082/assign/job/66968439-92ac-43a2-9165-f86582203315/
```

**Response**:

```
HTTP/1.1 503 Service Unavailable
```

### Conclusion on Circuit Breaker Use
The implementation of a circuit breaker, specifically **Hystrix**, proved highly effective in mitigating the effects of latency introduced by Chaos Monkey. It allowed the system to degrade gracefully by returning a **503 Service Unavailable** error, preventing the system from hanging indefinitely—an issue that would severely impact both reliability and user experience. This test emphasized the importance of incorporating circuit breakers into services to maintain resilience under high-stress conditions.

However, further testing with **JMeter** revealed that applying the circuit breaker to the `AssignJobToWorkerSchedulerWebController` caused interruptions in normal operations under high load. In response, we re-implemented the circuit breaker in the `RegisterWorkerWebController` of the **worker-pool** service, a less time-sensitive endpoint. This re-implementation demonstrates our ability to effectively apply a circuit breaker in a service context without disrupting critical operations.

To verify the new implementation, I followed the same testing procedure as before: updating the properties, restarting the service, and sending a POST request to the `pitas-workers` service. With Chaos Monkey enabled, the service returned a **503 Service Unavailable** response as expected. When Chaos Monkey was disabled, the service responded with a **200 OK**, confirming the circuit breaker functioned as intended.

By relocating the circuit breaker to a non-critical path, we successfully preserved system resilience while minimizing unnecessary interruptions in regular operations. Furthermore, it makes sense to place the breaker on the registration endpoint, as workers attempt to register multiple times, allowing for quicker recovery from any failures.

## 6. Conclusion
The chaos testing conducted on the **Pitas Scheduler** and **Pitas Workers** services exposed several resilience weaknesses, particularly in the memory management of the worker service and the handling of exceptions. Latency and application kill tests showed that while the services are functional under stress, user experience and service reliability can degrade without proper safeguards such as circuit breakers.

## 7. Next Steps
1. **Extend Circuit Breaker Implementation**:  
   Currently, circuit breakers have been successfully applied to one endpoint. To enhance resilience, circuit breakers should be extended to other critical endpoints in both the **Scheduler** and **Workers** services. This would allow smoother recovery from failures and prevent the services from being overwhelmed or crashing entirely during high-stress scenarios.

2. **Improve Memory Management**:  
   The **Workers** service crashed during the memory assault, indicating that memory management needs to be optimized. Possible improvements include setting memory limits for services, tuning JVM heap settings, and introducing smarter caching mechanisms to avoid excessive memory consumption during peak usage.

3. **Enhance Exception Handling**:  
   Exception assaults revealed weaknesses in the handling of unexpected errors. Implementing better global exception handling, including fallbacks and logging, would help the system handle failures more gracefully. Additionally, introducing custom exceptions for domain-specific errors will ensure that services can recover from application-specific issues without failing entirely.

4. **Scheduler Enhancements**:
   - **Batch Job Reassignment**: Currently, the scheduler assigns jobs in a synchronous manner when a new job is added. An improvement would be to implement a batch process that can regularly scan for unassigned jobs and attempt to reassign them. This would ensure that jobs are not left unassigned in the event of temporary failures.
   - **Job Delivery Confirmation**: The scheduler should also periodically check whether assigned jobs have been successfully picked up by workers. If a job was assigned but not acknowledged by a worker, the scheduler could attempt to resend the job, improving job delivery reliability.

5. **Introduce Resilience Patterns**:  
   Introducing additional resilience patterns, such as bulkheads and retries, would further protect services from cascading failures and enable them to recover from transient issues like temporary network disruptions. 
