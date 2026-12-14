package com.pizzaria.storage;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.cloudinary.Cloudinary;
import com.pizzaria.exception.ExternalServiceException;

// Envia imagens para o Cloudinary na pasta products
@Component
public class CloudinaryImageStorage implements ImageStorage {

    private static final String FOLDER = "products";

    private final Cloudinary cloudinary;

    public CloudinaryImageStorage(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public String upload(byte[] bytes, String fileName) {
        // Nome único na pasta products: <timestamp>-<arquivo sem extensão>
        String publicId = System.currentTimeMillis() + "-" + withoutExtension(fileName);
        Map<String, Object> options = Map.of(
                "folder", FOLDER,
                "public_id", publicId,
                "resource_type", "image"
        );
        try {
            Map<?, ?> result = cloudinary.uploader().upload(bytes, options);
            Object secureUrl = result == null ? null : result.get("secure_url");
            if (secureUrl == null) {
                throw new ExternalServiceException("Falha ao enviar imagem para o Cloudinary");
            }
            return secureUrl.toString();
        } catch (ExternalServiceException exception) {
            throw exception;
        } catch (Exception exception) {
            // Qualquer erro do SDK vira erro de serviço externo (502)
            throw new ExternalServiceException("Falha ao enviar imagem para o Cloudinary");
        }
    }

    // Remove a extensão para o Cloudinary não repetir (.png.png)
    private String withoutExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }
}
