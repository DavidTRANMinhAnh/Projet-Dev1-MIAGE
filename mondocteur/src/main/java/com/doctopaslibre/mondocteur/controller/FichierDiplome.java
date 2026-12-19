package com.doctopaslibre.mondocteur.controller;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;

import com.doctopaslibre.mondocteur.entity.Document;
import com.doctopaslibre.mondocteur.service.DiplomeService;

/** Réponse HTTP qui affiche le fichier d'un diplôme dans le navigateur (médecin et modérateur). */
final class FichierDiplome {

    private FichierDiplome() {
    }

    static ResponseEntity<Resource> reponse(DiplomeService diplomeService, Document diplome) {
        // Type déduit de l'extension enregistrée (.pdf, .png, .jpg, .jpeg)
        MediaType type = MediaTypeFactory.getMediaType(diplome.getLien()).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(diplome.getLien()).build().toString())
                .body(new FileSystemResource(diplomeService.chemin(diplome)));
    }
}
