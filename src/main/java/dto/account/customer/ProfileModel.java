package dto.account.customer;

import dto.BaseModel;
import dto.UserRole;
import dto.account.AccountModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileModel extends BaseModel {
    long id;
    String username;
    String password;
    String name;
    String role;
    List<AccountModel> accounts;
}
