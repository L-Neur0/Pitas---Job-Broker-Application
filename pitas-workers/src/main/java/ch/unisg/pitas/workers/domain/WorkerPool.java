package ch.unisg.pitas.workers.domain;

import lombok.Getter;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

@Component
public class WorkerPool {
    @Getter
    private final WorkerPoolName workerPoolName;

    @Getter
    private final ListOfWorkers listOfWorkers;

    public WorkerPool() {
        this.workerPoolName = new WorkerPoolName("pitas-workers-tutors");
        this.listOfWorkers = new ListOfWorkers(new LinkedList<>());
    }

    public Worker addNewWorkerWithTypeAndLocation(Worker.WorkerType type, Worker.WorkerLocation location) {
        // Here we create the new worker
        Worker newWorker = new Worker(type, location);
        this.addNewWorkerToList(newWorker);

        return newWorker;
    }

    private void addNewWorkerToList(Worker newWorker) {
        listOfWorkers.value.add(newWorker);
        //This is a simple debug message to see that the worker list is growing with each new request
        System.out.println("Number of workers: " + listOfWorkers.value.size());
    }

    public void addExistingWorkerToPool(Worker existingWorker) {
        listOfWorkers.value.add(existingWorker);
    }

    public Worker retrieveWorkerById(Worker.WorkerId id)
        throws WorkerNotFoundError {

        for (Worker worker : listOfWorkers.value) {
            if (worker.getWorkerId().getValue().equalsIgnoreCase(id.getValue())) {
                return worker;
            }
        }
        throw new WorkerNotFoundError();
    }

//    public List<Worker> retrieveWorkersByType(Worker.WorkerType workerType) throws WorkerNotFoundError {
//        List<Worker> workers = new LinkedList<>();
//        for (Worker worker : listOfWorkers.value) {
//            if (worker.getWorkerType().getValue().equalsIgnoreCase(workerType.getValue())) {
//                workers.add(worker);
//            }
//        }
//        if (workers.isEmpty()) {
//            throw new WorkerNotFoundError();
//        }
//        return workers;
//    }

    public Worker retrieveWorkersByType(Worker.WorkerType workerType) throws WorkerNotFoundError {
        for (Worker worker : listOfWorkers.value) {
            if (worker.getWorkerType().getValue().equalsIgnoreCase(workerType.getValue())) {
                return worker;
            }
        }
        throw new WorkerNotFoundError();
    }

    @Value
    public static class WorkerPoolName {
        private String value;
    }

    @Value
    public static class ListOfWorkers {
        private List<Worker> value;
    }

}
