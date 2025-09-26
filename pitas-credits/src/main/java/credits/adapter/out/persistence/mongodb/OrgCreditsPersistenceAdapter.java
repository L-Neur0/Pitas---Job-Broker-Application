package credits.adapter.out.persistence.mongodb;

import credits.application.port.out.LoadOrgCreditsPort;
import credits.application.port.out.UpdateOrgCreditsPort;
import credits.domain.OrgCredits;
import credits.domain.OrgCreditsNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrgCreditsPersistenceAdapter implements LoadOrgCreditsPort, UpdateOrgCreditsPort {

    @Autowired
    private final OrgCreditsRepository orgCreditsRepository;

    private final OrgCreditsMapper orgCreditsMapper;

    public OrgCredits loadOrgCredits(OrgCredits.OrgId orgId) throws OrgCreditsNotFoundError {
        MongoOrgCreditsDocument document = orgCreditsRepository.findByOrgId(orgId.getValue());
        if (document == null) {
            throw new OrgCreditsNotFoundError();
        }
        return orgCreditsMapper.mapToDomainEntity(document);
    }

    @Override
    public void updateOrgCredits(OrgCredits orgCredits) {
                MongoOrgCreditsDocument document = orgCreditsMapper.mapToMongoDocument(orgCredits);
        orgCreditsRepository.save(document);

    }
}
