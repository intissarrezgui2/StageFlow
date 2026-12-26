package com.example.stageflowbackend.security;

import com.example.stageflowbackend.Entités.Administrateur;
import com.example.stageflowbackend.Entités.Utilisateur;
import com.example.stageflowbackend.enums.Role;
import com.example.stageflowbackend.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class InitialisationDonnees implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialisationDonnees.class);
    private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$.{53}$");

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminMotDePasse;

    public InitialisationDonnees(UtilisateurRepository utilisateurRepository,
                                 PasswordEncoder passwordEncoder,
                                 @Value("${app.admin.email}") String adminEmail,
                                 @Value("${app.admin.password}") String adminMotDePasse) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminMotDePasse = adminMotDePasse;
    }

    @Override
    public void run(ApplicationArguments args) {
        hacherLesAnciensMotsDePasse();
        creerAdministrateur();
    }

    // Les mots de passe encore en clair (comptes de test d'avant l'étape 7) sont hachés une seule fois
    private void hacherLesAnciensMotsDePasse() {
        int compteur = 0;
        for (Utilisateur u : utilisateurRepository.findAll()) {
            String mdp = u.getMotDePasse();
            if (mdp != null && !BCRYPT.matcher(mdp).matches()) {
                utilisateurRepository.mettreAJourMotDePasse(u.getId(), passwordEncoder.encode(mdp));
                compteur++;
            }
        }
        log.info("Mots de passe hachés au démarrage : {}", compteur);
    }

    private void creerAdministrateur() {
        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (utilisateurRepository.findByEmail(email).isPresent()) {
            log.info("Compte administrateur déjà présent : {}", email);
            return;
        }
        Administrateur admin = new Administrateur();
        admin.setNom("Admin");
        admin.setPrenom("StageFlow");
        admin.setEmail(email);
        admin.setMotDePasse(passwordEncoder.encode(adminMotDePasse));
        admin.setRole(Role.ADMIN);
        admin.setActif(true);
        utilisateurRepository.save(admin);
        log.info("Compte administrateur créé : {}", email);
    }
}