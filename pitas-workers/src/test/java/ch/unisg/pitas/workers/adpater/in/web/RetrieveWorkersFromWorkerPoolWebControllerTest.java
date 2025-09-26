//package ch.unisg.pitas.workers.adpater.in.web;
//
//import ch.unisg.pitas.workers.adapter.in.web.RetrieveWorkersFromWorkerPoolWebController;
//import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolQuery;
//import ch.unisg.pitas.workers.application.port.in.RetrieveWorkersFromWorkerPoolUseCase;
//import ch.unisg.pitas.workers.domain.Worker;
//import ch.unisg.pitas.workers.domain.WorkerPool;
//import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.Arrays;
//
//import static org.mockito.BDDMockito.eq;
//import static org.mockito.BDDMockito.then;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.hamcrest.Matchers.hasSize;
//import static org.hamcrest.Matchers.is;
//
//@WebMvcTest(controllers = RetrieveWorkersFromWorkerPoolWebController.class)
//public class RetrieveWorkersFromWorkerPoolWebControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private RetrieveWorkersFromWorkerPoolUseCase retrieveWorkersFromWorkerPoolUseCase;
//
//    @MockBean
//    private WorkerPool workerPool;
//
//    @Test
//    void testRetrieveWorkersSuccess() throws Exception {
//        String workerType = "calculator";
//        Worker worker1 = new Worker(new Worker.WorkerType(workerType), new Worker.WorkerLocation("http://localhost:8085/"));
//        Worker worker2 = new Worker(new Worker.WorkerType(workerType), new Worker.WorkerLocation("http://localhost:8086/"));
//
//        RetrieveWorkersFromWorkerPoolQuery query = new RetrieveWorkersFromWorkerPoolQuery(new Worker.WorkerType(workerType));
//
//        when(retrieveWorkersFromWorkerPoolUseCase.retrieveWorkersFromWorkerList(eq(workerPool), eq(query)))
//            .thenReturn(Arrays.asList(worker1, worker2));
//
//        mockMvc.perform(get("/workers/{workerType}", workerType))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$", hasSize(2)))
//            .andExpect(jsonPath("$[0].workerType.value", is(workerType)))
//            .andExpect(jsonPath("$[1].workerType.value", is(workerType)));
//
//        then(retrieveWorkersFromWorkerPoolUseCase).should()
//            .retrieveWorkersFromWorkerList(eq(workerPool), eq(query));
//    }
//
//    @Test
//    void testRetrieveWorkersNotFound() throws Exception {
//        String workerType = "nonexistent";
//        RetrieveWorkersFromWorkerPoolQuery query = new RetrieveWorkersFromWorkerPoolQuery(new Worker.WorkerType(workerType));
//
//        when(retrieveWorkersFromWorkerPoolUseCase.retrieveWorkersFromWorkerList(eq(workerPool), eq(query)))
//            .thenThrow(new WorkerNotFoundError());
//
//        mockMvc.perform(get("/workers/{workerType}", workerType))
//            .andExpect(status().isNotFound());
//
//        then(retrieveWorkersFromWorkerPoolUseCase).should()
//            .retrieveWorkersFromWorkerList(eq(workerPool), eq(query));
//    }
//}
//
