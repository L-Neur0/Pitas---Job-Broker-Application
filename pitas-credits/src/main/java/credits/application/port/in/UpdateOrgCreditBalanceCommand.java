package credits.application.port.in;

import common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class UpdateOrgCreditBalanceCommand extends SelfValidating<UpdateOrgCreditBalanceCommand> {

    @NotNull
    private final int amountToAdjust;  // The delta amount

    public UpdateOrgCreditBalanceCommand(int amountToAdjust) {
        this.amountToAdjust = amountToAdjust;
        this.validateSelf();
    }
}
