package com.github.petrovyegor.cloudfilestorage.dto.auth;

import lombok.Data;

@Data
//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor, поскольку final полей нет, то @RequredArgsConstructor отработает как @NoArgsConstructor
public class SignInRequestDto {//это дто используется в sign-in, в него помещаются введённые юзером логин и пароли, аннотаций @Size и @Pattern нет, чтобы не выдавать политику безопасности
    //@NotBlank(message = "Incorrect username or password")//проверил
    private final String username;
    //@NotBlank(message = "Incorrect username or password")//проверил
    private final String password;
}