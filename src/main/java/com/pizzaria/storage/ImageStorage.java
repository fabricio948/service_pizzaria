package com.pizzaria.storage;

// Contrato para guardar imagens em serviço externo e devolver a URL
public interface ImageStorage {

    String upload(byte[] bytes, String fileName);
}
