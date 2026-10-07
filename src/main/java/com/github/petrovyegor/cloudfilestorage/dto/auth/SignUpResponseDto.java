package com.github.petrovyegor.cloudfilestorage.dto.auth;

import lombok.Data;

@Data
//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor, поскольку final полей нет, то @RequredArgsConstructor отработает как @NoArgsConstructor
public class SignUpResponseDto {//это дто используется в sign-up, в него помещаются введённые юзером логин и пароли
    private final String username;
}

