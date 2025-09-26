# PITAS Performance Test Report

## Overview

This document provides an overview of the performance and stress testing conducted on the **pitas-worker**, **pitas-scheduler**, and other services. The tests were executed using **JMeter** to evaluate the load handling capabilities of individual services as well as the entire system.

The following services were tested:
- Worker Services (Calculator and Weather)
- Scheduler Service
- Jobs Service

The tests were performed both on a local machine and on **SwitchVM5**.

## Test Configuration

### JMeter Setup

The following JMeter configurations were used to test the HTTP interfaces of the PITAS application:

1. **Thread Group Settings:**
   - **Number of Threads (Users):** Varying numbers of virtual users were used to simulate multiple requests.
   - **Ramp-Up Period:** Different ramp-up periods were set to observe how services behave under increasing load.
   - **Loop Count:** The tests were run multiple times to gather stable data.

### Services Tested

#### 1. **Worker - Weather**

- **Endpoint:** `/runjob`
- **Request Type:** POST
- **Request Body:**
    ```json
    {
      "jobId": "12345",
      "inputData": "St.Gallen"
    }
    ```
- **Purpose:** To test the weather worker that fetches and returns weather data from an external API based on input.

#### 2. **Worker - Calculator**

- **Endpoint:** `/runjob`
- **Request Type:** POST
- **Request Body:**
    ```json
    {
      "jobId": "12345",
      "inputData": "2+2"
    }
    ```
- **Purpose:** To test the calculator worker, which evaluates simple arithmetic expressions.

#### 3. **Scheduler**

- **Endpoint:** `/assign/job/{jobId}`
- **Request Type:** POST
- **Request Parameters:** The jobId of a previously created job.
- **Purpose:** To assign jobs to available workers and test the job scheduling mechanism under load.

#### 4. **Jobs**

- **Endpoint:** `/jobs/`
- **Request Type:** POST
- **Request Body:**
    ```json
    {
      "jobName": "CalculatorJob",
      "jobType": "calculator",
      "maxCredits": 100,
      "inputData": "2+2"
    }
    ```
- **Purpose:** To create new jobs in the system and verify job creation under load.

### Performance Testing Strategy

1. **Load Testing**
   - The load tests simulate multiple users interacting with the system simultaneously.
   - The focus is on understanding how the system handles typical user loads and the response times for each service.
   - Each service was tested in isolation as well as part of the entire PITAS application.

2. **Stress Testing**
   - The stress tests push the system beyond its typical usage, with an emphasis on identifying bottlenecks.
   - These tests were conducted with an increased number of threads (e.g., 100+ threads) and a reduced ramp-up period to observe how the system handles extreme loads.

## Test Plan Details

### 1. Load Testing for Workers

#### Weather Worker Load Test
- **Endpoint:** `/runjob`
- **Port Number:**  8085
- **Thread Group Configuration:**
  - **Threads:** 10, 20, 50, 100
  - **Ramp-Up Period:** 5 seconds
  - **Loop Count:** 5

#### Calculator Worker Load Test
- **Endpoint:** `/runjob`
- **Port Number:**  8086
- **Thread Group Configuration:**
  - **Threads:** 10, 20, 50, 100
  - **Ramp-Up Period:** 5 seconds
  - **Loop Count:** 5

### 2. Load Testing for Jobs and Scheduler
Test Plan 2 includes the tests for both **job creation** and **scheduler assignment**. This plan consists of two HTTP requests:

1. The first request is responsible for **creating a new job**.
2. The second request is for **assigning that job** to a worker using the scheduler.

In this test plan, we extract the `jobId` from the job creation response using a **regular expression extractor**. Once the job is successfully created, the extracted `jobId` is passed as an input for the job assignment request. This ensures that the job assignment step receives the correct `jobId` dynamically, allowing the scheduler to successfully assign the job.

- **Endpoint:** `/jobs/`
- **Port Number:**  8081
- **Thread Group Configuration:**
  - **Threads:** 10, 20, 50
  - **Ramp-Up Period:** 10 seconds
  - **Loop Count:** 10


- **Endpoint:** `/assign/job/{jobId}`
- **Port Number:**  8082
- **Thread Group Configuration:**
  - **Threads:** 10, 20, 50
  - **Ramp-Up Period:** 10 seconds
  - **Loop Count:** 10



### Stress Testing for Workers

#### Stress Test for Weather Worker
- **Endpoint:** `/runjob`
- **Thread Group Configuration:**
  - **Threads:** 100, 200, 300
  - **Ramp-Up Period:** 2 seconds
  - **Loop Count:** 10

#### Stress Test for Calculator Worker
- **Endpoint:** `/runjob`
- **Thread Group Configuration:**
  - **Threads:** 100, 200, 300
  - **Ramp-Up Period:** 2 seconds
  - **Loop Count:** 10

### Stress Testing for Scheduler

- **Endpoint:** `/assign/job/{jobId}`
- **Thread Group Configuration:**
  - **Threads:** 50, 70
  - **Ramp-Up Period:** 5 seconds
  - **Loop Count:** 10

## Results

### Load Testing

1. **Weather Worker Load Test local and VM**
   - **Result:** The service has absolutely no problem in the Weather Worker /runjob isolated. All the tests passed as successful requests supporting the load provided.

2. **Calculator Worker Load Test**
   - **Result:** The service has absolutely no problem in the Weather Worker /runjob isolated. All the tests passed as successul requests, supporting the load provided.
   - 
![image 1](./Jmeter_TestPlans&SummaryReports/SummaryReportTestPlan1.png)

3. **Jobs and Scheduler Load Test**
   - **Result:** The results of the load tests indicated that the **creation of new jobs** performed smoothly, even under heavy loads. There were no significant delays or errors during job creation, even when the system was handling multiple simultaneous requests.
   
![image 2](./Jmeter_TestPlans&SummaryReports/SummaryReportTestPlan2.png)

   However, during the **scheduler job assignment test** with **50 threads**, some issues were observed. Under closer inspection, we noticed that applying the circuit breaker to the 'AssignJobToWorkerSchedulerWebController' caused interruptions in normal operations under high load(60% error in the job assignment). In response, we re-implemented the circuit breaker in the RegisterWorkerWebController of the worker-pool service, a less time-sensitive endpoint. This re-implementation demonstrates our ability to effectively apply a circuit breaker in a service context without disrupting critical operations.
By relocating the circuit breaker to a non-critical path, we successfully preserved system resilience while minimizing unnecessary interruptions in regular operations, and took the results of the *Stress Testing for Scheduler*, locally, to endure also with 50 threads (10s, 5loops), with an astonishing result of more or less 17% error locally, on the VM (20 threads, 10s, 5loops) just 2% error, (more or less 45% error with 50 threads), as you can see in 'Summary report Test Plan 2' and 'Summary report Test Plan 2 VM' . 


### Stress Testing

1. **Weather Worker Stress Test**
   - **Result:** As mentioned above this service can handle even very stressful amount of requests without problems.
2. **Calculator Worker Stress Test**
   - **Result:** As mentioned above this service can handle even very stressful amount of requests without problems.
3. **Jobs and Scheduler Stress Test**
   - The errors that resulted above here are even bigger, especially on the VM, the server gets overloaded and the 'error' in the assignments increases. 

## Conclusions and Recommendations

- **Current Limitations:** Our current limitation is in between 30 to 50 threads, depending on the server (local or VM),  that crashes the assignment service in the scheduler due to synchronous calls. 
- **Improvements Needed:** We will need to delve into this problem and find a solution for an efficient job assignment, that could handle increasing number of threads. Probably, it would be beneficial in the future to change this communication to an Event Driven communication, to avoid this synchronous calls issue.

