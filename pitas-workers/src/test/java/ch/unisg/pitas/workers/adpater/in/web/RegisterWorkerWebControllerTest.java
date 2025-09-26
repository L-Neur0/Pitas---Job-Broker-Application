//package ch.unisg.pitas.workers.adpater.in.web;
//
//import ch.unisg.pitas.workers.adapter.in.web.RegisterWorkerWebController;
//import ch.unisg.pitas.workers.application.port.in.RegisterWorkerCommand;
//import ch.unisg.pitas.workers.application.port.in.RegisterWorkerUseCase;
//import ch.unisg.pitas.workers.domain.Worker;
//import ch.unisg.pitas.workers.domain.WorkerPool;
//import org.json.JSONObject;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import static org.mockito.BDDMockito.eq;
//import static org.mockito.BDDMockito.then;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//import static org.springframework.http.MediaType.APPLICATION_JSON;
//
//@WebMvcTest(controllers = RegisterWorkerWebController.class)
//public class RegisterWorkerWebControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private RegisterWorkerUseCase registerWorkerUseCase;
//
//    @MockBean
//    private WorkerPool workerPool;
//
//    @Test
//    void testRegisterWorker() throws Exception {
//        String workerType = "calculator";
//        String workerLocation = "http://localhost:8085/";
//        String jsonPayload = new JSONObject()
//            .put("type", workerType)
//            .put("location", workerLocation)
//            .toString();
//
//        RegisterWorkerCommand registerWorkerCommand = new RegisterWorkerCommand(
//                new Worker.WorkerId(),
//            new Worker.WorkerType(workerType),
//            new Worker.WorkerLocation(workerLocation)
//        );
//
//        mockMvc.perform(post("/workers/register")
//                .contentType(APPLICATION_JSON)
//                .content(jsonPayload))
//            .andExpect(status().isCreated());
//
//        then(registerWorkerUseCase).should().registerWorker(eq(workerPool), eq(registerWorkerCommand));
//    }
//}
