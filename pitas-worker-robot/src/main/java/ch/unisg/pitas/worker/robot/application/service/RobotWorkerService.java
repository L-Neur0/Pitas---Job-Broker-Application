package ch.unisg.pitas.worker.robot.application.service;

import ch.unisg.ics.interactions.wot.td.ThingDescription;
import ch.unisg.ics.interactions.wot.td.affordances.ActionAffordance;
import ch.unisg.ics.interactions.wot.td.affordances.Form;
import ch.unisg.ics.interactions.wot.td.clients.TDHttpRequest;
import ch.unisg.ics.interactions.wot.td.clients.TDHttpResponse;
import ch.unisg.ics.interactions.wot.td.schemas.DataSchema;
import ch.unisg.ics.interactions.wot.td.schemas.ObjectSchema;
import ch.unisg.ics.interactions.wot.td.security.APIKeySecurityScheme;
import ch.unisg.ics.interactions.wot.td.security.SecurityScheme;
import ch.unisg.ics.interactions.wot.td.vocabularies.TD;
import ch.unisg.ics.interactions.wot.td.vocabularies.WoTSec;
import ch.unisg.pitas.worker.robot.domain.JobResult;
import ch.unisg.pitas.worker.robot.domain.RegisterWorkerRequestDTO;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

import java.io.IOException;

import java.util.*;

@Service
@RestController
public class RobotWorkerService {

    @Value("${pitas.workers-baseuri}")
    private String workerPoolUrl;

    @Value("${baseuri}")
    private String workerBaseUri;

    private static final int MAX_RETRIES = 5;
    private static final int RETRY_DELAY_MS = 15000; // 15 seconds

    private static final Logger LOGGER = LogManager.getLogger(RobotWorkerService.class);
    private static final String OPERATOR_NAME = "Lorenzo Sciarretta";
    private static final String OPERATOR_EMAIL = "lorenzo.sciarretta@student.unisg.ch";


    public RobotWorkerService(HttpRequestHandlerAdapter httpRequestHandlerAdapter) {
    }

    @EventListener(ContextRefreshedEvent.class)
    public void registerWorker() {
        RestTemplate restTemplate = new RestTemplate();
        RegisterWorkerRequestDTO request = new RegisterWorkerRequestDTO();
        request.setType("robot");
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
        WorkerRobotUriQueryService service = new WorkerRobotUriQueryService();

        try{
            ThingDescription robotTD = service.searchRobotTD();
            System.out.println("Robot found: " + robotTD.getTitle());
            //initializeRobot(robotTD);
            System.out.println("Robot initialized");
            moveRobot(robotTD);
            LOGGER.info("Robot moved");
           // initializeRobot(robotTD);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    /**
     * Method to register an operator
     * @param Td
     * @return
     * @throws IOException
     */

    public String registerOperator(ThingDescription Td) throws IOException {
        try {
            System.out.println("td: " + Td);
            Set<String> actions = Td.getSemanticTypes();
            System.out.println("Looking for action:" + actions);
            Optional<ActionAffordance> action = Td.getActionByName("registerOperator");
            Optional<Form> form = Optional.empty();

            if (action.isPresent()) {
                form = action.get().getFirstForm();
            }

            if (form.isPresent()) {
                TDHttpRequest request = new TDHttpRequest(form.get(), TD.invokeAction);

                Map<String, Object> body = new HashMap<>();
                body.put("http://xmlns.com/foaf/0.1/Name", OPERATOR_NAME);
                body.put("http://xmlns.com/foaf/0.1/Mbox", OPERATOR_EMAIL);
                Optional<DataSchema> bodySchema = action.get().getInputSchema();
                request.setObjectPayload((ObjectSchema) bodySchema.get(), body);

                TDHttpResponse response = request.execute();

                if (response.getStatusCode() == 200) {
                    LOGGER.info("Received response \n");
                    LOGGER.info("Response with headrers: " + response.getHeaders());
                    String locationHeader = response.getHeaders().get("location");
                    String token = locationHeader.substring(locationHeader.lastIndexOf("/") + 1);
                    LOGGER.info(" REGISTERED OPERATOR with Token: " + token);
                    return token;
                }

                LOGGER.error("Error when registering operator: " + response.getPayload().get());
            }
            return "Error";

        } catch (IOException e) {
            System.out.println("Robot occupied, remove current operator from swaggerhub");
            throw new RuntimeException(e);
        }
    }


    /**
     * Method to delete an operator
     * @param token
     * @param td
     * @return
     * @throws IOException
     */
    private boolean deleteOperator(ThingDescription td, String token) {
        try {
            // Find the "removeOperator" action in the Thing Description
            Optional<ActionAffordance> deregisterAction = td.getActionByName("removeOperator");
            if (deregisterAction.isPresent()) {
                Optional<Form> deregisterForm = deregisterAction.get().getFirstFormForOperationType(TD.invokeAction);
                if (deregisterForm.isPresent()) {
                    // Retrieve the required input schema and prepare the payload
                    Map<String, Object> deregisterPayload = new HashMap<>();
                    deregisterPayload.put("token", token); // Replace with the actual token used during registration
                    Map<String, DataSchema> uriVariables = deregisterAction.get().getUriVariables().get();
                    TDHttpRequest request = new TDHttpRequest(deregisterForm.get(), TD.invokeAction, uriVariables, deregisterPayload);

                    TDHttpResponse response = request.execute();
                    if (response.getStatusCode() == 200 || response.getStatusCode() == 204) {
                        System.out.println("Operator deregistred successfully with token: " + token);
                        return true;
                    } else {
                        System.out.println("Failed to deregister operator. HTTP status: " + response.getStatusCode());
                        return false;
                    }
                }

            }
        } catch (Exception e) {
//            System.out.println("Error while deregistering operator from robot " + robotUri + ": " + e.getMessage());
        }
        return false;
    }


    // Initialize the robot
    public void initializeRobot(ThingDescription robot){
        Optional<ActionAffordance> action = robot.getActionByName("initialize");

        Optional<Form> form = Optional.empty();
        if (action.isPresent()) {
            form = action.get().getFirstForm();
        }
        if (form.isPresent()) {
            TDHttpRequest request = new TDHttpRequest(form.get(), TD.invokeAction);

            try {
                TDHttpResponse response = request.execute();
                LOGGER.info("Robot initialized with status code: " + response.getStatusCode());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }


    // Move the robot
    private void setTarget(ThingDescription robot, String token) {
        try {
            System.out.println("Moving robot...");

            Optional<ActionAffordance> action = robot.getActionByName("setTarget");
            Optional<Form> form = Optional.empty();

            if (action.isPresent()) {
                form = action.get().getFirstForm();
            }

            if (form.isPresent()) {
                System.out.println("Form Target: " + form.get().getTarget());
                TDHttpRequest request = new TDHttpRequest(form.get(), TD.invokeAction);

                Map<String, Object> coordinate = new HashMap<>();
                coordinate.put("x", 500);
                coordinate.put("y", 0);
                coordinate.put("z", 700);

                Map<String, Object> rotation = new HashMap<>();
                rotation.put("roll", 90);
                rotation.put("pitch", 20);
                rotation.put("yaw", 90);

                Map<String, Object> target = new HashMap<>();
                target.put("coordinate", coordinate);
                target.put("rotation", rotation);

                Map<String, Object> body = new HashMap<>();
                body.put("target", target);
                body.put("speed", 60);

                Optional<DataSchema> bodySchema = action.get().getInputSchema();
                if (bodySchema.isPresent() && bodySchema.get() instanceof ObjectSchema) {
                    request.setObjectPayload((ObjectSchema) bodySchema.get(), body);
                } else {
                    throw new RuntimeException("Input schema for 'setTarget' not found or invalid.");
                }

                Optional<SecurityScheme> securityScheme = robot.getFirstSecuritySchemeByType(WoTSec.APIKeySecurityScheme);
                if (securityScheme.isPresent()) {
                    request.setAPIKey((APIKeySecurityScheme) securityScheme.get(), token);
                } else {
                    throw new RuntimeException("API Key security scheme not found.");
                }

                TDHttpResponse response = request.execute();
                System.out.println("Response from set Target: " + response.getStatusCode());
            } else {
                throw new RuntimeException("Form for 'setTarget' not found.");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error while setting target for the robot.", e);
        }
    }

    public void moveRobot(ThingDescription cherryBotTD) throws IOException {
        try {
            String Mytoken = registerOperator(cherryBotTD);
            System.out.println("Operator registered with token: " + Mytoken);
            setTarget(cherryBotTD, Mytoken);
            // Wait for the robot to finish moving then remove the operator
            try {
                Thread.sleep(50000);
                deleteOperator(cherryBotTD, Mytoken);
                System.out.println("Operator deleted: " + Mytoken);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } catch (RuntimeException e) {
            if (e.getMessage().contains("401")) {
                String token = getOperator(cherryBotTD);
                deleteOperator(cherryBotTD, token);
                moveRobot(cherryBotTD);
            }
        }

    }


    public String getOperator (ThingDescription Td) throws IOException {
        Optional<ActionAffordance> action = Td.getActionByName("operator");
        Optional<Form> form = Optional.empty();
        if (action.isPresent()) {
            form = action.get().getFirstForm();
        } else { throw new RuntimeException("Action not found");}

        if (form.isPresent()) {
            TDHttpRequest request = new TDHttpRequest(form.get(), TD.invokeAction);
            TDHttpResponse response = request.execute();
            String locationHeader = response.getHeaders().get("location");
            String token = locationHeader.substring(locationHeader.lastIndexOf("/") + 1);

            return token;
        }
        return "Error";
    }

}
