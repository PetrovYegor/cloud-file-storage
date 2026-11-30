package com.github.petrovyegor.cloudfilestorage.controller;

import com.github.petrovyegor.cloudfilestorage.dto.TestDto;
import com.github.petrovyegor.cloudfilestorage.model.ResourcePath;
import com.github.petrovyegor.cloudfilestorage.model.ResourceType;
import com.github.petrovyegor.cloudfilestorage.security.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController//Контроллер, возвращающий данные (JSON), а не view
@RequestMapping("api/resource")//Базовый путь для всего контроллера
public class ResourceController {

    /*
    Получение информации о ресурсе
    GET /resource?path=$path
    Для всех запросов ниже, параметр path - полный путь к ресурсу в url-encoded формате. Путь к папке должен заканчиваться на /. Это необходимо, чтобы отличить папку и файл с одинаковым названием, которые могут сосуществовать вместе в одной корневой директории.
    Ответ в случае успеха: 200 OK со следующим телом (application/json):

    {
      "path": "folder1/folder2/", // путь к папке, в которой лежит ресурс
      "name": "file.txt",
      "size": 123, // размер файла в байтах. Если ресурс - папка, это поле отсутствует
      "type": "FILE" // DIRECTORY или FILE
    }
    Коды ошибок:
    400 - невалидный или отсутствующий путь
    401 - пользователь не авторизован
    404 - ресурс не найден
    500 - неизвестная ошибка

     */
//    @GetMapping()//если в аннотации оставить пустоту, то запрос вида localhost:8080/api/resource?path=test попадёт в метод. А если добавить в скобки ("/"), то запрос не попадёт, потому что он будет ожидать на конце запроса слеш, т.е. localhost:8080/api/resource?path=test/
//    //Раньше в Spring по умолчанию было включено свойство useTrailingSlashMatch, которое позволяло маппингу /users соответствовать и запросу /users, и /users/ . Однако начиная с Spring Framework 6.0 это поведение было признано устаревшим и отключено по умолчанию
//    public ResponseEntity<TestDto> getResourceInfo(@RequestParam("path") String resourcePath, @AuthenticationPrincipal UserDetailsImpl user){//Про аннотацию @AuthenticationPrincipal можно почитать в обсидиане "Немного про Principal и как с ним работать"
//        String rootPath = PathResolver.ownerPrefix(user.getId());
//        String fullPath = PathResolver.getFullPath(resourcePath, user.getId());
//        TestDto t = new TestDto(rootPath,fullPath);
//        return ResponseEntity.ok(t);
//    }
/*
------------------------
Удаление ресурса
DELETE /resource?path=$path
Ответ в случае успеха: 204 No Content без тела:
Коды ошибок:
400 - невалидный или отсутствующий путь
401 - пользователь не авторизован
404 - ресурс не найден
500 - неизвестная ошибка

 */
/*
------------------------
Скачивание ресурса
GET /resource/download?path=$path
Ответ в случае успеха - 200 OK и бинарное содержимое файла с Content-Type: application/octet-stream.
Папка скачивается в формате zip архива её содержимого.
Коды ошибок:
400 - невалидный или отсутствующий путь
401 - пользователь не авторизован
404 - ресурс не найден
500 - неизвестная ошибка

 */
/*
-----------------------
Переименование/перемещение ресурса
POST /resource/move?from=$from&to=$to
GET параметры - старый и новый полные пути к ресурсу в URL-encoded формате.
При переименовании меняется только имя файла
При перемещении меняется только путь к файлу
Ответ в случае успеха - 200 OK. Тело (application/json):

{
  "path": "folder1/folder2/", // путь к папке, в которой лежит перемещённый ресурс
  "name": "file.txt", // имя перемещённого ресурса
  "size": 123, // размер файла в байтах. Если ресурс - папка, это поле отсутствует
  "type": "FILE" // DIRECTORY или FILE
}
Коды ошибок:
400 - невалидный или отсутствующий путь
401 - пользователь не авторизован
404 - ресурс не найден
409 - ресурс, лежащий по пути to уже существует
500 - неизвестная ошибка

 */
/*
-----------------------------
Поиск
GET /resource/search?query=$query
GET параметр query - поисковый запрос в URL-encoded формате.
Ответ в случае успеха: 200 OK со следующим телом (application/json). Коллекция найденных ресурсов:

[
  {
    "path": "folder1/folder2/", // путь к папке, в которой лежит ресурс
    "name": "file.txt",
    "size": 123, // размер файла в байтах. Если ресурс - папка, это поле отсутствует
    "type": "FILE" // DIRECTORY или FILE
  }
]
Коды ошибок:
400 - невалидный или отсутствующий поисковый запрос
401 - пользователь не авторизован
500 - неизвестная ошибка

 */
/*
---------------------------------
Аплоад
POST resource?path=$path
GET параметр path - путь к папке, в которую мы загружаем ресурс(ы).
Тело запроса содержит данные из file input в формате MultipartFile. Если в имени файла будет указана поддиректория (например, upload_folder/test.txt) - то при загрузке в storage_folder/ будет создана такая директория. В итоге файл после загрузки будет находиться в storage_folder/upload_folder/test.txt. Это позволяет загружать файлы, папки и рекурсивно вложенные подпапки одним запросом.
Ответ в случае успеха: 201 Created со следующим телом (application/json). Коллекция загруженных ресурсов:

[
  {
    "path": "folder1/folder2/", // путь к папке, в которой лежит ресурс
    "name": "file.txt",
    "size": 123, // размер файла в байтах. Если ресурс - папка, это поле отсутствует
    "type": "FILE" // DIRECTORY или FILE
  }
]
Коды ошибок:

400 - невалидное тело запроса
409 - файл уже существует
401 - пользователь не авторизован
500 - неизвестная ошибка

 */
    //@PostMapping()
    @GetMapping()
    public ResponseEntity<TestDto> upload(@RequestParam("path") String urlPath
            //, @RequestParam("file") MultipartFile file
            , @AuthenticationPrincipal UserDetailsImpl user) {
        //String contentType = file.getContentType(); // браузер уже определил тип пока закомменчу, можно сохранить тип из запроса в бд минио
//пост метод, который должен по идее запихнуть
// мультипарт
// , контент тайп
// , путь и мб что-то ещё в какое-то дто
        ResourcePath resourcePath = ResourcePath.parseUserDirectory(user.getId(),urlPath);
        String a = resourcePath.getRootPath();
        String b = resourcePath.parentPath();
        String c = resourcePath.getRelativePath();
        String d = resourcePath.getName();
        String e = resourcePath.getFullPath();
        ResourceType f = resourcePath.getType();
        boolean g = resourcePath.isRoot();
        boolean h = resourcePath.isDirectory();
        TestDto t = new TestDto(a,b,c,d,e,f,g,h);
        return ResponseEntity.ok(t);
    }

/*
--------------------------------------
Папки
Получение информации о содержимом папки
GET /directory?path=$path
Ответ в случае успеха: 200 OK со следующим телом (application/json). Коллекция ресурсов, лежащих в папке (не рекурсивно):

[
  {
    "path": "folder1/folder2/", // путь к папке, в которой лежит ресурс
    "name": "file.txt",
    "size": 123, // размер файла в байтах. Если ресурс - папка, это поле отсутствует
    "type": "FILE" // DIRECTORY или FILE
  }
]
Коды ошибок:

400 - невалидный или отсутствующий путь
401 - пользователь не авторизован
404 - папка не существует
500 - неизвестная ошибка

*/
/*
-----------------------------
Создание пустой папки
POST /directory?path=$path
Ответ в случае успеха: 201 Created со следующим телом (application/json). Ресурс созданной папки:

{
  "path": "folder1/folder2/", // путь к папке, в которой лежит ресурс
  "name": "folder3",
  "type": "DIRECTORY"
}
Коды ошибок:

400 - невалидный или отсутствующий путь к новой папке
401 - пользователь не авторизован
404 - Родительская папка не существует
409 - папка уже существует
500 - неизвестная ошибка
*/
}
