package credits.application.service;

import credits.application.port.in.UpdateOrgCreditBalanceCommand;
import credits.application.port.in.UpdateOrgCreditBalanceUseCase;
import credits.application.port.out.LoadOrgCreditsPort;
import credits.application.port.out.UpdateOrgCreditsPort;
import credits.domain.OrgCredits;
import credits.domain.OrgCreditsNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateOrgCreditBalanceService implements UpdateOrgCreditBalanceUseCase {

    private final UpdateOrgCreditsPort updateOrgCreditsInRepositoryPort;
    private final LoadOrgCreditsPort loadOrgCreditsFromRepositoryPort;

    @Override
    public OrgCredits.CreditBalance updateCredits(OrgCredits orgCredits, UpdateOrgCreditBalanceCommand command) {

        int currentBalance = orgCredits.getCreditBalance().getValue();
        if (currentBalance <= 0) {
            try {
                OrgCredits loadedOrgCredits = loadOrgCreditsFromRepositoryPort.loadOrgCredits(orgCredits.getOrgId());
                currentBalance = loadedOrgCredits.getCreditBalance().getValue();
            } catch (OrgCreditsNotFoundError e) {
                updateOrgCreditsInRepositoryPort.updateOrgCredits(orgCredits);
            }
        }

        if (currentBalance + command.getAmountToAdjust() < 0) {
            throw new IllegalArgumentException("Cannot adjust balance to negative value");
        }

        int newBalance = currentBalance + command.getAmountToAdjust();
        orgCredits.setCreditBalance(new OrgCredits.CreditBalance(newBalance));

        updateOrgCreditsInRepositoryPort.updateOrgCredits(orgCredits);

        return new OrgCredits.CreditBalance(newBalance);
    }
}
