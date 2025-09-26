package credits.adapter.out.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrgCreditsRepository extends MongoRepository<MongoOrgCreditsDocument, String> {

    MongoOrgCreditsDocument findByOrgId(String orgId);
}
