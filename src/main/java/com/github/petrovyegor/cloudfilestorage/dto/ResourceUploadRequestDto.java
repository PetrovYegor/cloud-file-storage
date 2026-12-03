package com.github.petrovyegor.cloudfilestorage.dto;

import com.github.petrovyegor.cloudfilestorage.model.ResourcePath;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor, поскольку final полей нет, то @RequredArgsConstructor отработает как @NoArgsConstructor
public class ResourceUploadRequestDto {//дто используется в ResourceController в методе upload
    private final MultipartFile file;
    private final ResourcePath resourcePath;
    private final long size;
}
