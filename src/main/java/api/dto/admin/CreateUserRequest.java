package api.dto.admin;

import api.annotations.GeneratingRule;
import api.configs.Config;
import api.dto.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateUserRequest extends BaseModel {
    @GeneratingRule(regexp = "^[A-Za-z0-9]{3,15}$")
    private String username;
    @GeneratingRule(regexp = "^[A-Z]{3}[a-z]{4}[0-9]{3}[$%&]{2}$")
    private String password;
    @GeneratingRule(regexp = "^USER$")
    private String role;

    public static CreateUserRequest getAdminUser() {
        return CreateUserRequest.builder()
                                .username(Config.getProperty("admin.username"))
                                .password(Config.getProperty("admin.password"))
                                .build();
    }
}
