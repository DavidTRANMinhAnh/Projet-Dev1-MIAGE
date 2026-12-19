package com.doctopaslibre.mondocteur.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.doctopaslibre.mondocteur.entity.Diplomer;
import com.doctopaslibre.mondocteur.entity.DiplomerId;
import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.entity.Medecin;
import com.doctopaslibre.mondocteur.repository.DiplomerRepository;
import com.doctopaslibre.mondocteur.repository.DocumentRepository;
import com.doctopaslibre.mondocteur.repository.UtilisateurRepository;

/**
 * US.M.4 : dépôt des diplômes par le médecin connecté.
 *  - le fichier (PDF ou image, 5 Mo max) est enregistré dans un dossier local (propriété app.diplomes.dossier) ;
 *  - une ligne "document" (verifier = false) et une ligne "diplomer" (lien médecin-document) sont créées ;
 *  - un médecin refusé qui dépose un nouveau diplôme repasse "en attente" (Medecin.deposerDiplome).
 */
@Service
public class DiplomeService {

    /** Taille maximale d'un diplôme : 5 Mo. */
    public static final long TAILLE_MAX = 5L * 1024 * 1024;

    private final DocumentRepository documentRepository;
    private final DiplomerRepository diplomerRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final Path dossier;

    public DiplomeService(DocumentRepository documentRepository,
                          DiplomerRepository diplomerRepository,
                          UtilisateurRepository utilisateurRepository,
                          @Value("${app.diplomes.dossier:diplomes}") String dossier) {
        this.documentRepository = documentRepository;
        this.diplomerRepository = diplomerRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    /** Le médecin connecté, retrouvé par son e-mail. */
    public Medecin medecin(String email) {
        return utilisateurRepository.findByAdressemailIgnoreCase(email)
                .filter(u -> u instanceof Medecin)
                .map(u -> (Medecin) u)
                .orElseThrow(() -> new IllegalArgumentException("Médecin introuvable."));
    }

    /** Diplômes d'un médecin, du plus ancien au plus récent. */
    public List<Document> diplomes(Integer codeMedecin) {
        return diplomerRepository.findByIdCode(codeMedecin).stream()
                .map(Diplomer::getId1)
                .sorted(Comparator.comparing(Document::getId))
                .toList();
    }

    /**
     * Dépose un diplôme pour le médecin connecté.
     *
     * @throws IllegalArgumentException si aucun fichier, mauvais format ou fichier trop lourd
     */
    // shortcut: synchronized ne couvre pas la fin de la transaction : deux dépôts au même instant peuvent
    // calculer le même "plus grand id + 1" (le second échoue). Passer à une colonne identity si cela gêne.
    @Transactional
    public synchronized Document deposer(MultipartFile fichier, String email) {
        Medecin medecin = medecin(email);
        if (fichier == null || fichier.isEmpty()) {
            throw new IllegalArgumentException("Choisissez un fichier.");
        }
        String nomOriginal = fichier.getOriginalFilename();
        // Même règle que le prototype : PDF ou image seulement
        if (!Medecin.formatDiplomeAccepte(nomOriginal)) {
            throw new IllegalArgumentException("Format refusé : seuls les fichiers PDF, PNG, JPG et JPEG sont acceptés.");
        }
        if (fichier.getSize() > TAILLE_MAX) {
            throw new IllegalArgumentException("Fichier trop lourd : 5 Mo maximum.");
        }

        // Nom choisi par le serveur (jamais celui de l'utilisateur) : pas de "../" possible
        String extension = nomOriginal.substring(nomOriginal.lastIndexOf('.')).toLowerCase();
        Document document = new Document();
        document.setId(documentRepository.findTopByOrderByIdDesc().map(d -> d.getId() + 1).orElse(1));
        document.setNom(nomOriginal.length() > 50 ? nomOriginal.substring(0, 50) : nomOriginal);
        document.setLien(UUID.randomUUID() + extension);
        document.setVerifier(false);
        document.setDatecreation(LocalDate.now());
        documentRepository.save(document);

        DiplomerId id = new DiplomerId();
        id.setCode(medecin.getId());
        id.setId(document.getId());
        Diplomer lien = new Diplomer();
        lien.setId(id);
        lien.setCode(medecin);
        lien.setId1(document);
        diplomerRepository.save(lien);

        // Règle du prototype : un médecin refusé repasse "en attente"
        medecin.deposerDiplome(document);
        utilisateurRepository.save(medecin);

        // Fichier écrit en dernier : en cas d'erreur, les lignes en base sont annulées (@Transactional)
        try {
            Files.createDirectories(dossier);
            fichier.transferTo(dossier.resolve(document.getLien()));
        } catch (IOException e) {
            throw new IllegalStateException("Le fichier n'a pas pu être enregistré.", e);
        }
        return document;
    }

    /**
     * Fichier d'un diplôme du médecin connecté (un médecin ne voit que ses diplômes).
     *
     * @throws IllegalArgumentException si le diplôme n'existe pas ou appartient à un autre médecin
     */
    public Document diplomeDuMedecin(Integer idDocument, String email) {
        Medecin medecin = medecin(email);
        return diplomerRepository.findByIdId(idDocument)
                .filter(d -> medecin.getId().equals(d.getId().getCode()))
                .map(Diplomer::getId1)
                .orElseThrow(() -> new IllegalArgumentException("Diplôme introuvable."));
    }

    /**
     * N'importe quel diplôme (pour le modérateur, qui doit les vérifier).
     *
     * @throws IllegalArgumentException si ce document n'est pas un diplôme
     */
    public Document diplome(Integer idDocument) {
        return diplomerRepository.findByIdId(idDocument)
                .map(Diplomer::getId1)
                .orElseThrow(() -> new IllegalArgumentException("Diplôme introuvable."));
    }

    /** Chemin du fichier d'un diplôme sur le serveur (toujours dans le dossier des diplômes). */
    public Path chemin(Document document) {
        Path chemin = dossier.resolve(document.getLien()).normalize();
        if (!chemin.startsWith(dossier) || !Files.isRegularFile(chemin)) {
            throw new IllegalArgumentException("Fichier du diplôme introuvable.");
        }
        return chemin;
    }
}
