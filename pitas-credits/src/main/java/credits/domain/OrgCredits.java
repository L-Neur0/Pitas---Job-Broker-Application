package credits.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class OrgCredits {

    @Getter
    @Setter
    private CreditBalance creditBalance;

    @Getter
    private final OrgId orgId;

        public OrgCredits() {
        this.orgId = new OrgId("pitas-credits-default-org");
        this.creditBalance = new CreditBalance(0);
    }

    // Constructor from repository
    public OrgCredits(OrgId orgId, CreditBalance creditBalance) {
        this.orgId = orgId;
        this.creditBalance = creditBalance;
    }

    @Value
    public static class OrgId {
        String value;
    }

    @Value
    public static class CreditBalance {
        int value;
    }
}

