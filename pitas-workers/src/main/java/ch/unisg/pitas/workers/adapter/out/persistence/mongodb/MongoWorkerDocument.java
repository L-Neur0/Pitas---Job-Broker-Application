package ch.unisg.pitas.workers.adapter.out.persistence.mongodb;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "workers")
public class MongoWorkerDocument {

    @Id
    public String workerId;

    public String workerType;
    public String workerStatus;
    public String workerLocation;
    public String workerPoolName;


    public MongoWorkerDocument(String workerId, String workerType, String workerStatus, String workerLocation, String workerPoolName
                               ) {
        this.workerId = workerId;
        this.workerType = workerType;
        this.workerStatus = workerStatus;
        this.workerLocation = workerLocation;
        this.workerPoolName = workerPoolName;

    }
}

