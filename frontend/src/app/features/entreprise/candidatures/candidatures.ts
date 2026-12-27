import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_CANDIDATURE, LABEL_STATUT_CANDIDATURE } from '../../../core/models/enums';
import { Candidature, OffreStage } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CandidatureService } from '../../../core/services/candidature.service';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { ToastService } from '../../../core/services/toast.service';
import { telechargerFichier } from '../../../core/utils/fichiers';
import { Badge } from '../../../shared/components/badge/badge';

/** Candidatures reçues, par offre : accepter, refuser, télécharger le CV. */
@Component({
  selector: 'app-candidatures-entreprise',
  imports: [RouterLink, DatePipe, FormsModule, Badge],
  templateUrl: './candidatures.html',
})
export class CandidaturesEntreprise implements OnInit {
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly candidatureService = inject(CandidatureService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly libelle = LABEL_STATUT_CANDIDATURE;
  protected readonly couleur = COULEUR_STATUT_CANDIDATURE;
  protected readonly offres = signal<OffreStage[]>([]);
  protected readonly offreChoisie = signal<number | null>(null);
  protected readonly candidatures = signal<Candidature[]>([]);
  protected readonly chargement = signal(true);
  protected readonly chargementListe = signal(false);
  protected readonly erreur = signal('');
  protected readonly enCours = signal<number | null>(null);

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.entrepriseService.getOffres(utilisateur.id).subscribe({
      next: (liste) => {
        // Seules les offres déjà publiées (ou clôturées) peuvent avoir des candidatures
        const avecCandidatures = liste.filter((o) => o.statut === 'PUBLIEE' || o.statut === 'CLOTUREE');
        this.offres.set(avecCandidatures);
        this.chargement.set(false);
        if (avecCandidatures.length > 0) this.choisir(avecCandidatures[0].id);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected choisir(valeur: number | string): void {
    const offreId = Number(valeur);
    if (!Number.isInteger(offreId) || offreId <= 0) return;
    this.offreChoisie.set(offreId);
    this.chargementListe.set(true);
    this.candidatureService.getByOffre(offreId).subscribe({
      next: (liste) => {
        this.candidatures.set(liste);
        this.chargementListe.set(false);
      },
      error: (e: ApiError) => {
        this.candidatures.set([]);
        this.chargementListe.set(false);
        this.toast.error(e.message);
      },
    });
  }

  protected decider(c: Candidature, action: 'accepter' | 'refuser'): void {
    const verbe = action === 'accepter' ? 'Accepter' : 'Refuser';
    if (!window.confirm(`${verbe} la candidature de ${c.etudiant.prenom} ${c.etudiant.nom} ?`)) return;
    this.enCours.set(c.id);
    const requete$ =
      action === 'accepter' ? this.candidatureService.accepter(c.id) : this.candidatureService.refuser(c.id);
    requete$.subscribe({
      next: (maj) => {
        this.candidatures.update((l) => l.map((x) => (x.id === maj.id ? maj : x)));
        this.enCours.set(null);
        this.toast.success(action === 'accepter' ? 'Candidature acceptée.' : 'Candidature refusée.');
      },
      error: (e: ApiError) => {
        this.enCours.set(null);
        this.toast.error(e.message);
      },
    });
  }

  protected telechargerCv(c: Candidature): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.entrepriseService.telechargerCvCandidat(utilisateur.id, c.etudiant.id).subscribe({
      next: (blob) => telechargerFichier(blob, `CV-${c.etudiant.prenom}-${c.etudiant.nom}.pdf`),
      error: (e: ApiError) => this.toast.error(e.message),
    });
  }
}
