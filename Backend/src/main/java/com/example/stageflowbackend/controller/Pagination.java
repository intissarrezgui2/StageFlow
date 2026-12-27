package com.example.stageflowbackend.controller;

import com.example.stageflowbackend.exception.ErreurApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Locale;
import java.util.Set;

// Outils de pagination/tri pour les listes d'offres.
// Sans paramètre page/size : liste complète (comportement d'avant).
public final class Pagination {

    private static final int TAILLE_PAR_DEFAUT = 10;
    private static final int TAILLE_MAX = 50;

    // Seuls ces champs sont autorisés pour le tri
    private static final Set<String> CHAMPS_TRI = Set.of("id", "titre", "dateLimite", "duree");

    private Pagination() {
    }

    public static Pageable construire(Integer page, Integer size, String tri, String ordre) {
        if (page != null && page < 0) {
            throw ErreurApiException.requeteInvalide("Le numéro de page doit être supérieur ou égal à 0");
        }
        if (size != null && (size < 1 || size > TAILLE_MAX)) {
            throw ErreurApiException.requeteInvalide("La taille de page doit être comprise entre 1 et " + TAILLE_MAX);
        }

        boolean paginer = page != null || size != null;
        Sort sort = Sort.unsorted();

        if (tri != null && !tri.isBlank()) {
            if (!CHAMPS_TRI.contains(tri)) {
                throw ErreurApiException.requeteInvalide(
                        "Tri invalide : utilisez id, titre, dateLimite ou duree");
            }
            sort = Sort.by(direction(ordre), tri);
            if (!"id".equals(tri)) {
                sort = sort.and(Sort.by("id"));      // départage les égalités : pages stables
            }
        } else if (paginer) {
            sort = Sort.by("id");                    // pages stables même sans tri demandé
        }

        if (!paginer) {
            return sort.isSorted() ? Pageable.unpaged(sort) : Pageable.unpaged();
        }
        return PageRequest.of(
                page == null ? 0 : page,
                size == null ? TAILLE_PAR_DEFAUT : size,
                sort);
    }

    private static Sort.Direction direction(String ordre) {
        if (ordre == null || ordre.isBlank() || "asc".equalsIgnoreCase(ordre.trim())) {
            return Sort.Direction.ASC;
        }
        if ("desc".equals(ordre.trim().toLowerCase(Locale.ROOT))) {
            return Sort.Direction.DESC;
        }
        throw ErreurApiException.requeteInvalide("Ordre invalide : utilisez asc ou desc");
    }

    // Le corps reste un simple tableau ; les infos de pagination sont dans les en-têtes
    public static <T> ResponseEntity<List<T>> reponse(Page<T> resultat, Pageable pageable) {
        ResponseEntity.BodyBuilder reponse = ResponseEntity.ok();
        if (pageable.isPaged()) {
            reponse.header("X-Total-Count", String.valueOf(resultat.getTotalElements()))
                    .header("X-Total-Pages", String.valueOf(resultat.getTotalPages()))
                    .header("X-Page", String.valueOf(pageable.getPageNumber()))
                    .header("X-Size", String.valueOf(pageable.getPageSize()));
        }
        return reponse.body(resultat.getContent());
    }
}
