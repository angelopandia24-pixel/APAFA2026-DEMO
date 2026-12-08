package pe.edu.apafa.service;

import pe.edu.apafa.auditoria.model.ArchivoCloud;
import pe.edu.apafa.auditoria.service.IFileStorageService;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.net.http.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@Service
public class FileStorageService implements IFileStorageService {
    private static final long MAX = 100L * 1024 * 1024; // 100 MB
    private static final Set<String> ALLOWED_EXT = Set.of(
        "jpg", "jpeg", "png", "webp", "gif",
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt",
        "zip", "rar"
    );

    private final EntityManager em;
    private final Path localDir;
    private final String cloud, key, secret, profile;

    public FileStorageService(EntityManager em, @Value("${app.storage.local-dir:./uploads}") String localDir,
            @Value("${app.storage.cloudinary-cloud-name:}") String cloud, @Value("${app.storage.cloudinary-api-key:}") String key,
            @Value("${app.storage.cloudinary-api-secret:}") String secret, @Value("${spring.profiles.active:dev}") String profile) {
        this.em = em;
        this.localDir = Path.of(localDir).toAbsolutePath().normalize();
        this.cloud = cloud;
        this.key = key;
        this.secret = secret;
        this.profile = profile;
    }

    @Override
    public ArchivoCloud store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Adjunte un archivo o corroborante digital.");
        if (file.getSize() > MAX) throw new IllegalArgumentException("El archivo supera el lÃ­mite permitido de 100 MB.");

        String orig = Objects.requireNonNullElse(file.getOriginalFilename(), "archivo.bin");
        String ext = orig.contains(".") ? orig.substring(orig.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("Formato no soportado (." + ext + "). Permitidos: JPG, PNG, WEBP, PDF, Word, Excel, PowerPoint, TXT, ZIP o RAR.");
        }
        String type = Objects.requireNonNullElse(file.getContentType(), "application/octet-stream");

        try {
            String url;
            if (!cloud.isBlank() && !key.isBlank() && !secret.isBlank()) {
                url = uploadCloudinary(file);
            } else {
                if (profile.contains("prod")) throw new IllegalStateException("Configure Cloudinary en producciÃ³n.");
                Files.createDirectories(localDir);
                String name = UUID.randomUUID() + "." + ext;
                Files.write(localDir.resolve(name), file.getBytes(), StandardOpenOption.CREATE_NEW);
                url = "/archivos/" + name;
            }
            ArchivoCloud a = new ArchivoCloud();
            a.setNombreOriginal(orig);
            a.setTipoMime(type);
            a.setTamanioBytes(file.getSize());
            a.setUrlPublica(url);
            a.setFechaCarga(Instant.now());
            em.persist(a);
            return a;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo almacenar el archivo.", e);
        }
    }

    private String uploadCloudinary(MultipartFile file) throws IOException {
        String timestamp = Long.toString(Instant.now().getEpochSecond());
        String folder = "apafa/comprobantes";
        String signature = sha1("folder=" + folder + "&timestamp=" + timestamp + secret);
        String boundary = "----Apafa" + UUID.randomUUID();
        var bytes = new java.io.ByteArrayOutputStream();
        writePart(bytes, boundary, "file", null, file.getBytes(), file.getOriginalFilename(), file.getContentType());
        writePart(bytes, boundary, "api_key", key, null, null, null);
        writePart(bytes, boundary, "timestamp", timestamp, null, null, null);
        writePart(bytes, boundary, "folder", folder, null, null, null);
        writePart(bytes, boundary, "signature", signature, null, null, null);
        bytes.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.cloudinary.com/v1_1/" + cloud + "/auto/upload"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(bytes.toByteArray())).build();
        HttpResponse<String> response;
        try {
            response = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Carga interrumpida.", e);
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) throw new IllegalStateException("Cloudinary rechazÃ³ la carga.");
        var matcher = java.util.regex.Pattern.compile("\\\"secure_url\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(response.body());
        if (!matcher.find()) throw new IllegalStateException("Cloudinary no devolviÃ³ una URL segura.");
        return matcher.group(1);
    }

    private static void writePart(java.io.OutputStream out, String b, String name, String value, byte[] data, String filename, String mime) throws IOException {
        out.write(("--" + b + "\r\nContent-Disposition: form-data; name=\"" + name + "\"" + (filename == null ? "" : "; filename=\"" + filename.replace("\"", "") + "\"") + "\r\n" + (mime == null ? "" : "Content-Type: " + mime + "\r\n") + "\r\n").getBytes(StandardCharsets.UTF_8));
        if (data != null) out.write(data); else out.write(value.getBytes(StandardCharsets.UTF_8));
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    private static String sha1(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-1").digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
