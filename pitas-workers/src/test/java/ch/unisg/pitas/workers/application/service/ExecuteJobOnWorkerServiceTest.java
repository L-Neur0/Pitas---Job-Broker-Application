//package ch.unisg.pitas.workers.application.service;
//
//import ch.unisg.pitas.workers.application.port.in.ExecuteJobOnWorkerCommand;
//import ch.unisg.pitas.workers.application.port.out.ExecuteJobOnWorkerPort;
//import ch.unisg.pitas.workers.application.port.out.SendJobFinishedEventPort;
//import ch.unisg.pitas.workers.application.port.out.SendJobStartedEventPort;
//import ch.unisg.pitas.workers.domain.JobExecutionData;
//import ch.unisg.pitas.workers.domain.Worker;
//import ch.unisg.pitas.workers.domain.WorkerPool;
//import ch.unisg.pitas.workers.domain.WorkerNotFoundError;
//import org.junit.jupiter.api.Test;
//import org.mockito.InOrder;
//import org.mockito.Mockito;
//
//import static org.mockito.Mockito.*;
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class ExecuteJobOnWorkerServiceTest {
//
//    @Test
//    public void testExecuteJobOnWorker() throws WorkerNotFoundError {
//        WorkerPool workerPool = Mockito.mock(WorkerPool.class);
//        SendJobStartedEventPort sendJobStartedEventPort = Mockito.mock(SendJobStartedEventPort.class);
//        ExecuteJobOnWorkerPort executeJobOnWorkerPort = Mockito.mock(ExecuteJobOnWorkerPort.class);
//        SendJobFinishedEventPort sendJobFinishedEventPort = Mockito.mock(SendJobFinishedEventPort.class);
//        ExecuteJobOnWorkerService executeJobOnWorkerService = new ExecuteJobOnWorkerService(sendJobStartedEventPort, executeJobOnWorkerPort, sendJobFinishedEventPort);
//
//        ExecuteJobOnWorkerCommand command = new ExecuteJobOnWorkerCommand(
//                new Worker.WorkerId("worker1"),
//                new JobExecutionData.JobId("job1"),
//                new JobExecutionData.InputData("input")
//        );
//        JobExecutionData.OutputData expectedOutput = new JobExecutionData.OutputData("result");
//
//        Worker worker = new Worker(new Worker.WorkerId("worker1"), new Worker.WorkerType("calculator"), new Worker.WorkerStatus(Worker.Status.OPEN), new Worker.WorkerLocation("http://localhost:8085/"));
//        when(workerPool.retrieveWorkerById(command.getWorkerId())).thenReturn(worker);
//        when(executeJobOnWorkerPort.executeJob(worker.getWorkerLocation(), command.getJobId(), command.getInputData())).thenReturn(expectedOutput);
//
//        executeJobOnWorkerService.executeJobOnWorker(workerPool, command);
//
//        InOrder inOrder = inOrder(sendJobStartedEventPort, workerPool, executeJobOnWorkerPort, sendJobFinishedEventPort);
//
//        inOrder.verify(sendJobStartedEventPort).sendJobStartedEvent(eq(command.getJobId()));
//        inOrder.verify(workerPool).retrieveWorkerById(eq(command.getWorkerId()));
//        inOrder.verify(executeJobOnWorkerPort).executeJob(eq(worker.getWorkerLocation()), eq(command.getJobId()), eq(command.getInputData()));
//        inOrder.verify(sendJobFinishedEventPort).sendJobFinishedEvent(eq(command.getJobId()), eq(expectedOutput));
//
//        assertThat(expectedOutput.getValue()).isEqualTo("result");
//    }
//}