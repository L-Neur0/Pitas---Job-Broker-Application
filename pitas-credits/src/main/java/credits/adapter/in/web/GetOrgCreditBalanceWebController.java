package credits.adapter.in.web;

import credits.application.port.in.GetOrgCreditBalanceUseCase;
import credits.domain.OrgCredits;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST controller to handle requests for fetching an organization's credit balance.
 */
@RestController
@RequiredArgsConstructor
public class GetOrgCreditBalanceWebController {

    // Lombok's @RequiredArgsConstructor will automatically inject this dependency
    private final GetOrgCreditBalanceUseCase getOrgCreditBalanceUseCase;

    @Autowired
    private final OrgCredits orgCredits;

    @GetMapping("/credits")
    public ResponseEntity<OrgCredits.CreditBalance> getOrganizationCreditBalance() {
        try {
            // Fetch the credit balance from the use case
            OrgCredits.CreditBalance balance = getOrgCreditBalanceUseCase.getCreditBalance(orgCredits);

            // Return the balance with a 200 OK response
            return new ResponseEntity<>(balance, HttpStatus.OK);
        } catch (Exception e) {
            // If the organization is not found, return 404 Not Found
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not fetch credit balance", e);
        }
    }
}
