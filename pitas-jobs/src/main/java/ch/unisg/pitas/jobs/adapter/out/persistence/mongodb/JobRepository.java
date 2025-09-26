package ch.unisg.pitas.jobs.adapter.out.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends MongoRepository<MongoJobDocument,String> {

    public MongoJobDocument findByJobId(String jobId, String jobListName);

    public List<MongoJobDocument> findByJobListName(String jobListName);
}
