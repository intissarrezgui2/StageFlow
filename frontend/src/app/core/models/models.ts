import {
  Role,
  StatutCandidature,
  StatutOffre,
  StatutSignalement,
  StatutVerification,
  TypeStage,
} from './enums';

/* ------------------------------------------------------------------ *
 *  Modèles reçus du Backend (miroir des DTO Java, voir README du Backend).
 *  Les champs optionnels (?) peuvent valoir null côté Backend.
 *  Le mot de passe n'est JAMAIS renvoyé par l'API.
 * ------------------------------------------------------------------ */

export interface Competence {
  id: number;
  nom: string;
}

/** Résumé PUBLIC d'une entreprise (dans les offres) : pas d'email ni de statut. */
export interface EntrepriseResume {
  id: number;
  nomEntreprise?: string | null;
  description?: string | null;
  secteur?: string | null;
  localisation?: string | null;
  siteWeb?: string | null;
}

/** Offre de stage telle que renvoyée par toutes les routes /api/offres et /api/candidatures. */
export interface OffreStage {
  id: number;
  titre: string;
  description?: string | null;
  domaine?: string | null;
  typeStage?: TypeStage | null;
  /** Durée en mois. */
  duree?: number | null;
  localisation?: string | null;
  /** Date au format ISO "AAAA-MM-JJ". */
  dateLimite?: string | null;
  statut: StatutOffre;
  entreprise: EntrepriseResume;
  competencesRequises: Competence[];
}

/** Étudiant tel que vu par une entreprise ou l'admin (sans cvPath, avec aUnCv). */
export interface EtudiantResume {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone?: string | null;
  formation?: string | null;
  etablissement?: string | null;
  niveau?: string | null;
  ville?: string | null;
  competences: Competence[];
  aUnCv: boolean;
}

export interface Candidature {
  id: number;
  /** Date au format ISO "AAAA-MM-JJ". */
  dateCandidature: string;
  statut: StatutCandidature;
  etudiant: EtudiantResume;
  offre: OffreStage;
}

/** Profil complet de l'étudiant (GET /api/etudiants/{id} : lui-même ou admin). */
export interface Etudiant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean;
  formation?: string | null;
  etablissement?: string | null;
  niveau?: string | null;
  ville?: string | null;
  telephone?: string | null;
  /** Nom interne du fichier CV (non modifiable par le client). */
  cvPath?: string | null;
  competences: Competence[];
}

/** Profil complet de l'entreprise (GET /api/entreprises/{id} : propriétaire ou admin). */
export interface Entreprise {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean;
  nomEntreprise?: string | null;
  description?: string | null;
  secteur?: string | null;
  localisation?: string | null;
  siteWeb?: string | null;
  statut: StatutVerification;
}

/** Ligne des listes d'administration (GET /api/admin/utilisateurs et /entreprises). */
export interface UtilisateurAdmin {
  id: number;
  email: string;
  nom: string;
  prenom: string;
  role: Role;
  actif: boolean;
  statutVerification: StatutVerification | null;
  nomEntreprise: string | null;
}

export interface Signalement {
  id: number;
  motif: string;
  dateSignalement: string;
  statut: StatutSignalement;
  auteurId: number;
  offreId: number;
  offreTitre: string;
}

export interface StatistiquesAdmin {
  etudiants: number;
  entreprises: number;
  entreprisesEnAttente: number;
  entreprisesVerifiees: number;
  entreprisesRefusees: number;
  offres: number;
  offresEnAttente: number;
  offresPubliees: number;
  offresCloturees: number;
  offresRefusees: number;
  candidatures: number;
  candidaturesEnAttente: number;
  candidaturesAcceptees: number;
  signalementsEnAttente: number;
}

/* ------------------------------------------------------------------ *
 *  Authentification
 * ------------------------------------------------------------------ */

/** Utilisateur connecté (partie "utilisateur" de la réponse de POST /api/auth/login). */
export interface SessionUser {
  id: number;
  email: string;
  role: Role;
  nom: string;
  prenom: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  /** Durée de validité du jeton, en secondes. */
  expiresIn: number;
  utilisateur: SessionUser;
}

/* ------------------------------------------------------------------ *
 *  Modèles envoyés au Backend (corps des requêtes POST / PUT).
 * ------------------------------------------------------------------ */

export interface InscriptionEtudiant {
  nom: string;
  prenom: string;
  email: string;
  motDePasse: string;
  formation?: string | null;
  etablissement?: string | null;
  niveau?: string | null;
  ville?: string | null;
  telephone?: string | null;
}

export interface InscriptionEntreprise {
  nom: string;
  prenom: string;
  email: string;
  motDePasse: string;
  nomEntreprise: string;
  description?: string | null;
  secteur?: string | null;
  localisation?: string | null;
  siteWeb?: string | null;
}

/**
 * Profil étudiant modifiable (PUT /api/etudiants/{id}).
 * Le Backend remplace TOUS ces champs : toujours renvoyer le profil complet.
 */
export interface ProfilEtudiant {
  nom: string;
  prenom: string;
  formation?: string | null;
  etablissement?: string | null;
  niveau?: string | null;
  ville?: string | null;
  telephone?: string | null;
}

/** Profil entreprise modifiable (PUT /api/entreprises/{id}) : même remarque. */
export interface ProfilEntreprise {
  nom: string;
  prenom: string;
  nomEntreprise: string;
  description?: string | null;
  secteur?: string | null;
  localisation?: string | null;
  siteWeb?: string | null;
}

/** Corps de POST /api/offres et PUT /api/offres/{id}. */
export interface OffreRequest {
  titre: string;
  description?: string | null;
  domaine?: string | null;
  typeStage?: TypeStage | null;
  duree?: number | null;
  localisation?: string | null;
  dateLimite?: string | null;
  /** Obligatoire à la création : doit être l'entreprise connectée. */
  entreprise?: { id: number };
}

/** Filtres de GET /api/offres/recherche (tous optionnels). */
export interface RechercheOffres {
  domaine?: string;
  localisation?: string;
  competenceId?: number | null;
}

/** Pagination et tri demandés au Backend (tous optionnels côté API). */
export interface ParamsPage {
  page: number;
  size: number;
  tri?: 'id' | 'titre' | 'dateLimite' | 'duree';
  ordre?: 'asc' | 'desc';
}

/** Une page de résultats, reconstruite à partir des en-têtes X-Total-Count, X-Total-Pages... */
export interface PageResultat<T> {
  elements: T[];
  total: number;
  totalPages: number;
  page: number;
  size: number;
}
