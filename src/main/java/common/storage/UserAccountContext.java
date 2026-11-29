package common.storage;

import api.dto.account.AccountModel;
import api.dto.admin.CreateUserResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserAccountContext {

    private CreateUserResponse user;
    private AccountModel account;
}
