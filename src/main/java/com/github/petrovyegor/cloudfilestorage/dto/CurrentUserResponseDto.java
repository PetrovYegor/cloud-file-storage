package com.github.petrovyegor.cloudfilestorage.dto;

import lombok.Data;

@Data
//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor, поскольку final полей нет, то @RequredArgsConstructor отработает как @NoArgsConstructor
public class CurrentUserResponseDto {//это дто используется в по адресу user/me в UserController
    private final String username;
}
