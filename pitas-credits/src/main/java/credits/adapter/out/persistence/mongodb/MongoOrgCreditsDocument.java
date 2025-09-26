package credits.adapter.out.persistence.mongodb;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "orgCredits")
public class MongoOrgCreditsDocument {

    @Id
    private String orgId;
    private int creditBalance;

    public MongoOrgCreditsDocument(String orgId, int creditBalance) {
        this.orgId = orgId;
        this.creditBalance = creditBalance;
    }
}
