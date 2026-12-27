package com.example.stageflowbackend.security;

import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.repository.CandidatureRepository;
import com.example.stageflowbackend.repository.OffreStageRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.function.BiPredicate;

@Component
public class Autorisations {

    private final OffreStageRepository offreStageRepository;
    private final CandidatureRepository candidatureRepository;

    public Autorisations(OffreStageRepository offreStageRepository,
                         CandidatureRepository candidatureRepository) {
        this.offreStageRepository = offreStageRepository;
        this.candidatureRepository = candidatureRepository;
    }

    // ----- Outils statiques (null-safe) -----

    public static Authentication authentificationCourante() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public static boolean estConnecte(Authentication a) {
        return a != null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken);
    }

    public static boolean aLeRole(Authentication a, Role role) {
        return estConnecte(a) && a.getAuthorities().stream()
                .anyMatch(g -> ("ROLE_" + role.name()).equals(g.getAuthority()));
    }

    public static boolean estAdmin(Authentication a) {
        return aLeRole(a, Role.ADMIN);
    }

    // Id de l'utilisateur lu dans le claim "uid" du jeton (null si pas de jeton)
    public static Long idUtilisateur(Authentication a) {
        if (estConnecte(a) && a instanceof JwtAuthenticationToken jeton) {
            Object uid = jeton.getToken().getClaim("uid");
            if (uid instanceof Number n) {
                return n.longValue();
            }
        }
        return null;
    }

    private static Long variable(RequestAuthorizationContext contexte, String nom) {
        try {
            return Long.valueOf(contexte.getVariables().get(nom));
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }

    // ----- Fabrique de règles -----

    // ADMIN : toujours autorisé. Sinon : rôle requis + prédicat (idRessource, idUtilisateur).
    private AuthorizationManager<RequestAuthorizationContext> regle(String variable,
                                                                    BiPredicate<Long, Long> proprietaire,
                                                                    Role... roles) {
        return (auth, contexte) -> {
            Authentication a = auth.get();
            if (estAdmin(a)) {
                return new AuthorizationDecision(true);
            }
            boolean roleOk = false;
            for (Role r : roles) {
                roleOk = roleOk || aLeRole(a, r);
            }
            Long idRessource = variable(contexte, variable);
            Long uid = idUtilisateur(a);
            boolean autorise = roleOk && idRessource != null && uid != null
                    && proprietaire.test(idRessource, uid);
            return new AuthorizationDecision(autorise);
        };
    }

    public AuthorizationManager<RequestAuthorizationContext> etudiantProprietaire(String variable) {
        return regle(variable, (id, uid) -> id.equals(uid), Role.ETUDIANT);
    }

    public AuthorizationManager<RequestAuthorizationContext> entrepriseProprietaire(String variable) {
        return regle(variable, (id, uid) -> id.equals(uid), Role.ENTREPRISE);
    }

    // Offre inexistante : on laisse passer, le contrôleur répondra 404
    public AuthorizationManager<RequestAuthorizationContext> proprietaireOffre(String variable) {
        return regle(variable,
                (id, uid) -> !offreStageRepository.existsById(id)
                        || offreStageRepository.existsByIdAndEntrepriseId(id, uid),
                Role.ENTREPRISE);
    }

    public AuthorizationManager<RequestAuthorizationContext> etudiantDeLaCandidature(String variable) {
        return regle(variable,
                (id, uid) -> !candidatureRepository.existsById(id)
                        || candidatureRepository.existsByIdAndEtudiantId(id, uid),
                Role.ETUDIANT);
    }

    public AuthorizationManager<RequestAuthorizationContext> entrepriseDeLaCandidature(String variable) {
        return regle(variable,
                (id, uid) -> !candidatureRepository.existsById(id)
                        || candidatureRepository.existsByIdAndOffreEntrepriseId(id, uid),
                Role.ENTREPRISE);
    }

    public AuthorizationManager<RequestAuthorizationContext> partieALaCandidature(String variable) {
        return regle(variable,
                (id, uid) -> !candidatureRepository.existsById(id)
                        || candidatureRepository.existsByIdAndEtudiantId(id, uid)
                        || candidatureRepository.existsByIdAndOffreEntrepriseId(id, uid),
                Role.ETUDIANT, Role.ENTREPRISE);
    }
}