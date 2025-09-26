package credits.application.port.in;

import credits.domain.OrgCredits;

public interface UpdateOrgCreditBalanceUseCase {
    OrgCredits.CreditBalance updateCredits(OrgCredits orgCredits, UpdateOrgCreditBalanceCommand command);
}
