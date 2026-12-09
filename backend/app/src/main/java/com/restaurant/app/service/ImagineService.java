package com.restaurant.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class ImagineService {

    private static final Set<String> EXTENSII = Set.of("jpg", "jpeg", "png");

    private final Path director;

    public ImagineService(@Value("${app.upload-dir:uploads/meniu}") String dir) throws IOException {
        this.director = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.director);
    }

    public Path getDirector() {
        return director;
    }

    public String salveaza(MultipartFile fisier) {
        if (fisier == null || fisier.isEmpty()) {
            throw new IllegalArgumentException("Fișierul este gol");
        }
        String extensie = extensie(fisier.getOriginalFilename());
        if (!EXTENSII.contains(extensie)) {
            throw new IllegalArgumentException("Sunt acceptate doar imagini JPG și PNG");
        }
        // verifică că e într-adevăr o imagine, nu doar un fișier redenumit
        try (InputStream in = fisier.getInputStream()) {
            if (ImageIO.read(in) == null) {
                throw new IllegalArgumentException("Fișierul nu este o imagine validă");
            }
            String nume = UUID.randomUUID() + "." + extensie;   // numele original nu se folosește
            fisier.transferTo(director.resolve(nume));
            return nume;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String extensie(String nume) {
        if (nume == null || !nume.contains(".")) return "";
        return nume.substring(nume.lastIndexOf('.') + 1).toLowerCase();
    }
}