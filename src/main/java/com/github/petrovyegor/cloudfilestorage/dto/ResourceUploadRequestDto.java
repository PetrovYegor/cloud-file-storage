package com.github.petrovyegor.cloudfilestorage.dto;

import com.github.petrovyegor.cloudfilestorage.model.StorageResource;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor, поскольку final полей нет, то @RequredArgsConstructor отработает как @NoArgsConstructor
public class ResourceUploadRequestDto {//дто используется в ResourceController в методе upload
    private final UUID userId;
    private final List<StorageResource> files;
}
