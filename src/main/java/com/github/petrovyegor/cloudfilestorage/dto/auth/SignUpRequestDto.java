package com.github.petrovyegor.cloudfilestorage.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor, поскольку final полей нет, то @RequredArgsConstructor отработает как @NoArgsConstructor
public class SignUpRequestDto {//это дто используется в sign-up, в него помещаются введённые юзером логин и пароли
    @NotBlank(message = "Username should not be empty")//проверил
    @Size(min = 4, max = 30, message = "Username should be between 4 and 30 characters")//проверил
    @Pattern(
            regexp = "^[a-zA-Z0-9_-]+$",//проверил
            message = "The username can only contain Latin letters, numbers, underscores (_), and hyphens (-)."
    )
    private final String username;
    @NotBlank(message = "Password should not be empty")//проверил
    @Size(min = 4, max = 20, message = "The password must be between 4 and 20 characters long, but must not contain any leading or trailing spaces.")//проверил
    private final String password;
}
