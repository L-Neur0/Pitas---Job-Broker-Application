package credits.application.port.out;

import credits.domain.OrgCredits;
import credits.domain.OrgCreditsNotFoundError;

public interface LoadOrgCreditsPort {
    OrgCredits loadOrgCredits(OrgCredits.OrgId orgId) throws OrgCreditsNotFoundError;
}
