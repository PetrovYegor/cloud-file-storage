//package com.github.petrovyegor.cloudfilestorage.service;
//
//import io.minio.MinioClient;
//import io.minio.errors.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.io.IOException;
//import java.security.InvalidKeyException;
//import java.security.NoSuchAlgorithmException;
//
//@Service
//public class ResourceService {
//    private final MinioClient minioClient;
//
//    @Autowired
//    public ResourceService(MinioClient minioClient) {
//        this.minioClient = minioClient;
//    }
//
//    private void test() throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
//        minioClient.putObject()
//    }
//}
