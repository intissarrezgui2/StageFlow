package com.example.stageflowbackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Service
public class CvStorageService {

    private static final byte[] SIGNATURE_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final Path dossier;

    public CvStorageService(@Value("${app.upload.cv-dir:uploads/cv}") String dossierCv) {
        this.dossier = Paths.get(dossierCv).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.dossier);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de créer le dossier des CV : " + this.dossier, e);
        }
    }

    // Type déclaré = PDF ET le contenu commence bien par %PDF-
    public boolean estUnPdf(MultipartFile fichier) {
        if (!"application/pdf".equalsIgnoreCase(fichier.getContentType())) {
            return false;
        }
        try (InputStream in = fichier.getInputStream()) {
            return Arrays.equals(in.readNBytes(SIGNATURE_PDF.length), SIGNATURE_PDF);
        } catch (IOException e) {
            return false;
        }
    }

    // Enregistre le fichier sous un nom généré par le serveur et renvoie ce nom
    public String stocker(Long etudiantId, MultipartFile fichier) {
        String nom = "cv_" + etudiantId + "_" + UUID.randomUUID() + ".pdf";
        try (InputStream in = fichier.getInputStream()) {
            Files.copy(in, dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Échec de l'enregistrement du CV", e);
        }
        return nom;
    }

    public Optional<Resource> charger(String nomFichier) {
        if (nomFichier == null) {
            return Optional.empty();
        }
        Path chemin = dossier.resolve(nomFichier).normalize();
        if (!chemin.startsWith(dossier) || !Files.isReadable(chemin)) {
            return Optional.empty();
        }
        return Optional.of(new PathResource(chemin));
    }

    public void supprimer(String nomFichier) {
        if (nomFichier == null) {
            return;
        }
        Path chemin = dossier.resolve(nomFichier).normalize();
        if (!chemin.startsWith(dossier)) {
            return;
        }
        try {
            Files.deleteIfExists(chemin);
        } catch (IOException e) {
            // fichier orphelin : sans gravité pour l'API
        }
    }
}
