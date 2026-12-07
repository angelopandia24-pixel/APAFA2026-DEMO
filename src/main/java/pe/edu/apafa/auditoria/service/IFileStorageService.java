package pe.edu.apafa.auditoria.service;

import org.springframework.web.multipart.MultipartFile;
import pe.edu.apafa.auditoria.model.ArchivoCloud;

public interface IFileStorageService {
    ArchivoCloud store(MultipartFile file);
}
