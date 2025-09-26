package credits.application.port.in;

import credits.domain.OrgCredits;
import credits.domain.OrgCreditsNotFoundError;

public interface GetOrgCreditBalanceUseCase {
    OrgCredits.CreditBalance getCreditBalance(OrgCredits orgCredits) throws OrgCreditsNotFoundError;

}
