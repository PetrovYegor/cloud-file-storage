package com.github.petrovyegor.cloudfilestorage.model;//package com.github.petrovyegor.cloudfilestorage.dto.minio;
////ObjectInfo. Record с размером, типом и ETag одного объекта. Это результат getObjectMetaData из интерфейса ObjectStorage.
//// Рекорд нужен, т.к. метод StatObjectResponse из SDK (библиотеки минио) сервис получает только нужные поля и не зависит от библиотеки.
////ETag (от англ. entity tag) — это заголовок HTTP-ответа, который служит уникальным идентификатором конкретной версии ресурса на сервере (обычно это хэш содержимого или номер ревизии). Он помогает управлять кэшированием, экономить трафик и предотвращать случайную перезапись данных при одновременном редактировании.
////редактировании. Подробнее см. HTTP ETag.
////
////Примеры использования
////
////• Проверка актуальности кэша (If-None-Match и 304 Not Modified):
////	1. Сервер отдаёт файл и заголовок, например: ETag: "a7c9-8912".
////	2. При повторном запросе браузер или CDN отправляет: If-None-Match: "a7c9-8912".
////	3. Если ресурс не изменился, сервер отвечает 304 Not Modified без тела ответа — клиент берёт данные из кэша и экономит трафик.
//

import lombok.Data;

////своими словами - дтошка возвращающая метадату по файлу/папке (без тела)
///
@Data
//@Data=@Getter+@Setter+@ToString+@EqualsAndHashCode+@RequiredArgsConstructor
public class ResourceMetadata {
    private final long size;
    private final String contentType;
    private final String etag;
}
