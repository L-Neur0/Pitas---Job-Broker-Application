package credits.adapter.in.web;

import credits.adapter.in.formats.UpdateOrgCreditBalanceRequestDTO;
import credits.application.port.in.UpdateOrgCreditBalanceCommand;
import credits.application.port.in.UpdateOrgCreditBalanceUseCase;
import credits.domain.OrgCredits;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
public class UpdateOrgCreditBalanceWebController {

    @Autowired
    private final OrgCredits orgCredits;

    private final UpdateOrgCreditBalanceUseCase updateOrgCreditsUseCase;

    @PatchMapping("/credits")
    public ResponseEntity<OrgCredits.CreditBalance> updateCredits(@RequestBody UpdateOrgCreditBalanceRequestDTO request) {
        UpdateOrgCreditBalanceCommand command = new UpdateOrgCreditBalanceCommand(request.getAmountToAdjust());
        try {
            OrgCredits.CreditBalance newBalance = updateOrgCreditsUseCase.updateCredits(orgCredits, command);
            return new ResponseEntity<OrgCredits.CreditBalance>(newBalance, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not update credit balance", e);
        }
    }
}
