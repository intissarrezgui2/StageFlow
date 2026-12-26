import { AbstractControl } from '@angular/forms';

/** Transforme un champ de formulaire vide en null (le Backend refuse "" pour le téléphone et le site web). */
export function nullSiVide(valeur: string | null | undefined): string | null {
  const nettoye = valeur?.trim();
  return nettoye ? nettoye : null;
}

/** Convertit une saisie numérique (ou vide) en nombre ou null. */
export function nombreOuNull(valeur: string | number | null | undefined): number | null {
  if (valeur === null || valeur === undefined || valeur === '') return null;
  const nombre = Number(valeur);
  return Number.isFinite(nombre) ? nombre : null;
}

/** Vrai si le champ est invalide ET que l'utilisateur l'a déjà touché (pour afficher l'erreur au bon moment). */
export function champInvalide(controle: AbstractControl | null): boolean {
  return !!controle && controle.invalid && (controle.touched || controle.dirty);
}

/** Motifs de validation identiques à ceux du Backend. */
export const MOTIF_TELEPHONE = /^(\+216)?[0-9]{8}$/;
export const MOTIF_SITE_WEB = /^https?:\/\/\S+$/;
