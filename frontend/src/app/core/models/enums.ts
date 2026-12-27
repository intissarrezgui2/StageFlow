/**
 * Types et libellés correspondant aux enums du Backend (package enums).
 * Les valeurs doivent rester IDENTIQUES à celles de Spring Boot.
 */
export type Role = 'ETUDIANT' | 'ENTREPRISE' | 'ADMIN';
export type StatutOffre = 'EN_ATTENTE' | 'PUBLIEE' | 'CLOTUREE' | 'REFUSEE';
export type StatutCandidature = 'EN_ATTENTE' | 'ACCEPTEE' | 'REFUSEE' | 'ANNULEE';
export type StatutVerification = 'EN_ATTENTE' | 'VERIFIEE' | 'REFUSEE';
export type TypeStage = 'INITIATION' | 'PERFECTIONNEMENT' | 'PFE' | 'ETE';
export type StatutSignalement = 'EN_ATTENTE' | 'TRAITE' | 'REJETE';

export const LABEL_ROLE: Record<Role, string> = {
  ETUDIANT: 'Étudiant',
  ENTREPRISE: 'Entreprise',
  ADMIN: 'Administrateur',
};

export const LABEL_STATUT_OFFRE: Record<StatutOffre, string> = {
  EN_ATTENTE: 'En attente de validation',
  PUBLIEE: 'Publiée',
  CLOTUREE: 'Clôturée',
  REFUSEE: 'Refusée',
};

export const LABEL_STATUT_CANDIDATURE: Record<StatutCandidature, string> = {
  EN_ATTENTE: 'En attente',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée',
  ANNULEE: 'Annulée',
};

export const LABEL_STATUT_VERIFICATION: Record<StatutVerification, string> = {
  EN_ATTENTE: 'En attente',
  VERIFIEE: 'Vérifiée',
  REFUSEE: 'Refusée',
};

export const LABEL_STATUT_SIGNALEMENT: Record<StatutSignalement, string> = {
  EN_ATTENTE: 'En attente',
  TRAITE: 'Traité',
  REJETE: 'Rejeté',
};

export const LABEL_TYPE_STAGE: Record<TypeStage, string> = {
  INITIATION: "Stage d'initiation",
  PERFECTIONNEMENT: 'Stage de perfectionnement',
  PFE: "Projet de fin d'études (PFE)",
  ETE: "Stage d'été",
};

/** Liste prête à l'emploi pour les menus déroulants des formulaires. */
export const OPTIONS_TYPE_STAGE: { value: TypeStage; label: string }[] = (
  Object.keys(LABEL_TYPE_STAGE) as TypeStage[]
).map((value) => ({ value, label: LABEL_TYPE_STAGE[value] }));

/** Couleur du badge (classe CSS globale) associée à chaque statut. */
export type CouleurBadge = 'success' | 'warning' | 'danger' | 'info' | 'neutral';

export const COULEUR_STATUT_OFFRE: Record<StatutOffre, CouleurBadge> = {
  EN_ATTENTE: 'warning',
  PUBLIEE: 'success',
  CLOTUREE: 'neutral',
  REFUSEE: 'danger',
};

export const COULEUR_STATUT_CANDIDATURE: Record<StatutCandidature, CouleurBadge> = {
  EN_ATTENTE: 'warning',
  ACCEPTEE: 'success',
  REFUSEE: 'danger',
  ANNULEE: 'neutral',
};

export const COULEUR_STATUT_VERIFICATION: Record<StatutVerification, CouleurBadge> = {
  EN_ATTENTE: 'warning',
  VERIFIEE: 'success',
  REFUSEE: 'danger',
};

export const COULEUR_STATUT_SIGNALEMENT: Record<StatutSignalement, CouleurBadge> = {
  EN_ATTENTE: 'warning',
  TRAITE: 'success',
  REJETE: 'neutral',
};
