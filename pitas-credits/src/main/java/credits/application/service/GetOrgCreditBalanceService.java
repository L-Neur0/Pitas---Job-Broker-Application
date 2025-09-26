package credits.application.service;

import credits.application.port.in.GetOrgCreditBalanceUseCase;
import credits.application.port.out.LoadOrgCreditsPort;
import credits.application.port.out.UpdateOrgCreditsPort;
import credits.domain.OrgCredits;
import credits.domain.OrgCreditsNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("getOrganizationCreditBalanceService")
@RequiredArgsConstructor
public class GetOrgCreditBalanceService implements GetOrgCreditBalanceUseCase {

    private final LoadOrgCreditsPort loadOrgCreditsFromRepositoryPort;
    private final UpdateOrgCreditsPort updateOrgCreditsInRepositoryPort;

    @Override
    public OrgCredits.CreditBalance getCreditBalance(OrgCredits orgCredits) {
        OrgCredits.CreditBalance balance = orgCredits.getCreditBalance();

        if (balance.getValue() <= 0) {
            try {
                OrgCredits loadedOrgCredits = loadOrgCreditsFromRepositoryPort.loadOrgCredits(orgCredits.getOrgId());
                return loadedOrgCredits.getCreditBalance();
            } catch (OrgCreditsNotFoundError e) { // If the organization is not found there is no db entry, so we create one
                updateOrgCreditsInRepositoryPort.updateOrgCredits(orgCredits);
                return balance;
            }
        } else {
            return balance;
        }
    }
}
