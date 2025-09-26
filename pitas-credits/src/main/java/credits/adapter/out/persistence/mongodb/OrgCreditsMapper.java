package credits.adapter.out.persistence.mongodb;

import credits.domain.OrgCredits;
import org.springframework.stereotype.Component;

@Component
public class OrgCreditsMapper {

    public OrgCredits mapToDomainEntity(MongoOrgCreditsDocument document) {
        OrgCredits orgCredits = new OrgCredits(
                new OrgCredits.OrgId(document.getOrgId()),
                new OrgCredits.CreditBalance(document.getCreditBalance())
        );
        return orgCredits;
    }

    public MongoOrgCreditsDocument mapToMongoDocument(OrgCredits orgCredits) {
        return new MongoOrgCreditsDocument(
                orgCredits.getOrgId().getValue(),
                orgCredits.getCreditBalance().getValue()
        );
    }
}
