#!/bin/bash

# Base URLs
SCHEDULER_URL="http://localhost:8082"
WORKER_URL="http://localhost:8083"
CHAOS_ACTUATOR="/actuator/chaosmonkey"

# Enable Chaos Monkey
enable_chaos_monkey() {
    local service_url="$1"
    echo "Enabling Chaos Monkey on $service_url..."
    curl -X POST "${service_url}${CHAOS_ACTUATOR}/enable" \
         -H "Content-Type: application/json"
    printf "\n\n"
}

# Disable Chaos Monkey
disable_chaos_monkey() {
    local service_url="$1"
    echo "Disabling Chaos Monkey on $service_url..."
    curl -X POST "${service_url}${CHAOS_ACTUATOR}/disable" \
         -H "Content-Type: application/json"
    printf "\n\n"
}

# Configure Chaos Monkey for Latency Assault
configure_latency_assault() {
    local service_url="$1"
    echo "Configuring Latency Assault on $service_url..."
    curl -X POST "${service_url}${CHAOS_ACTUATOR}/assaults" \
         -H "Content-Type: application/json" \
         -d '{"latencyRangeStart": 3000, "latencyRangeEnd": 5000, "latencyActive": true}'
    printf "\n\n"
}

# Configure Chaos Monkey for Exception Assault
configure_exception_assault() {
    local service_url="$1"
    echo "Configuring Exception Assault on $service_url..."
    curl -X POST "${service_url}${CHAOS_ACTUATOR}/assaults" \
         -H "Content-Type: application/json" \
         -d '{"exceptionsActive": true}'
    printf "\n\n"
}

# Configure Chaos Monkey for Memory Assault
configure_memory_assault() {
    local service_url="$1"
    echo "Configuring Memory Assault on $service_url..."
    curl -X POST "${service_url}${CHAOS_ACTUATOR}/assaults" \
         -H "Content-Type: application/json" \
         -d '{"memoryActive": true, "memoryMillisecondsHoldFilledMemory": 10000}'
    printf "\n\n"
}

# Configure Chaos Monkey for Kill App Assault
configure_killapp_assault() {
    local service_url="$1"
    echo "Configuring Kill App Assault on $service_url..."
    curl -X POST "${service_url}${CHAOS_ACTUATOR}/assaults" \
         -H "Content-Type: application/json" \
         -d '{"killApplicationActive": true}'
    printf "\n\n"
}

# Run Latency Assault Test
run_latency_test() {
    echo "Running Latency Test on /assign/job/..."
    curl -X POST "${SCHEDULER_URL}/assign/job/66968439-92ac-43a2-9165-f86582203315/"
    printf "\n\n"
}

# Run Exception Assault Test
run_exception_test() {
    echo "Running Exception Test on /execute/job..."
    curl -X POST "${WORKER_URL}/workers/aea4988d-38cc-475c-bf9d-d51d1acb3e74/execute" \
         -H "Content-Type: application/json" \
         -d '{"jobId": "66968439-92ac-43a2-9165-f86582203315", "input": "100*4"}'
    printf "\n\n"
}

# Run Memory Assault Test
run_memory_test() {
    echo "Running Memory Test on /register/worker..."
    curl -X POST "${WORKER_URL}/workers/register" \
         -H "Content-Type: application/json" \
         -d '{"type": "chaosmonkey", "location": "http://localhost:8083/chaosmonkey/"}'
    printf "\n\n"
}

# Run Kill App Assault Test
run_killapp_test() {
    echo "Running Kill App Test on /assign/job/..."
    curl -X POST "${SCHEDULER_URL}/assign/job/66968439-92ac-43a2-9165-f86582203315/" \
         -H "Content-Type: application/json"
    printf "\n\n"
}

# Run all chaos tests
run_all_tests() {

    # Latency Assault on Scheduler
    echo "**** Running Latency Assault Test on Scheduler...****"
    enable_chaos_monkey "$SCHEDULER_URL"
    configure_latency_assault "$SCHEDULER_URL"
    run_latency_test
    disable_chaos_monkey "$SCHEDULER_URL"
    printf "\n\n"

    # Exception Assault on Worker
    echo "**** Running Exception Assault Test on Worker...****"
    enable_chaos_monkey "$WORKER_URL"
    configure_exception_assault "$WORKER_URL"
    run_exception_test
    disable_chaos_monkey "$WORKER_URL"
    printf "\n\n"

    # Memory Assault on Worker
    echo "**** Running Memory Assault Test on Worker...****"
    enable_chaos_monkey "$WORKER_URL"
    configure_memory_assault "$WORKER_URL"
    run_memory_test
    disable_chaos_monkey "$WORKER_URL"
    printf "\n\n"

    # Kill App Assault on Scheduler
    echo "**** Running Kill App Assault Test on Scheduler...****"
    enable_chaos_monkey "$SCHEDULER_URL"
    configure_killapp_assault "$SCHEDULER_URL"
    run_killapp_test
    disable_chaos_monkey "$SCHEDULER_URL"
    printf "\n\n"
}

# Execute all tests
run_all_tests
