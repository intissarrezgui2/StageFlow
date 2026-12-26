import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiError } from '../../../core/models/api-error';
import { Competence, Etudiant } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CompetenceService } from '../../../core/services/competence.service';
import { EtudiantService } from '../../../core/services/etudiant.service';
import { ToastService } from '../../../core/services/toast.service';
import { telechargerFichier } from '../../../core/utils/fichiers';
import { MOTIF_TELEPHONE, champInvalide, nullSiVide } from '../../../core/utils/formulaires';

/** Profil étudiant : informations, compétences et CV (PDF). */
@Component({
  selector: 'app-profil-etudiant',
  imports: [ReactiveFormsModule],
  templateUrl: './profil.html',
})
export class ProfilEtudiantPage implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly etudiantService = inject(EtudiantService);
  private readonly competenceService = inject(CompetenceService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly invalide = champInvalide;
  protected readonly profil = signal<Etudiant | null>(null);
  protected readonly toutesCompetences = signal<Competence[]>([]);
  protected readonly selection = signal<Set<number>>(new Set());
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly envoi = signal(false);
  protected readonly envoiCompetences = signal(false);
  protected readonly envoiCv = signal(false);
  protected readonly erreursServeur = signal<Record<string, string>>({});

  protected readonly form = this.fb.group({
    nom: ['', [Validators.required]],
    prenom: ['', [Validators.required]],
    formation: [''],
    etablissement: [''],
    niveau: [''],
    ville: [''],
    telephone: ['', [Validators.pattern(MOTIF_TELEPHONE)]],
  });

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.competenceService.getAll().subscribe({
      next: (liste) => this.toutesCompetences.set(liste),
      error: () => this.toutesCompetences.set([]),
    });
    this.etudiantService.getById(utilisateur.id).subscribe({
      next: (etudiant) => {
        this.appliquer(etudiant);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  private appliquer(etudiant: Etudiant): void {
    this.profil.set(etudiant);
    this.selection.set(new Set(etudiant.competences.map((c) => c.id)));
    this.form.reset({
      nom: etudiant.nom,
      prenom: etudiant.prenom,
      formation: etudiant.formation ?? '',
      etablissement: etudiant.etablissement ?? '',
      niveau: etudiant.niveau ?? '',
      ville: etudiant.ville ?? '',
      telephone: etudiant.telephone ?? '',
    });
  }

  protected enregistrer(): void {
    const p = this.profil();
    if (!p) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.envoi.set(true);
    this.erreursServeur.set({});
    this.etudiantService
      .modifier(p.id, {
        nom: v.nom.trim(),
        prenom: v.prenom.trim(),
        formation: nullSiVide(v.formation),
        etablissement: nullSiVide(v.etablissement),
        niveau: nullSiVide(v.niveau),
        ville: nullSiVide(v.ville),
        telephone: nullSiVide(v.telephone),
      })
      .subscribe({
        next: (maj) => {
          this.appliquer(maj);
          this.envoi.set(false);
          this.toast.success('Profil enregistré.');
        },
        error: (e: ApiError) => {
          this.erreursServeur.set(e.errors);
          this.envoi.set(false);
          this.toast.error(e.message);
        },
      });
  }

  protected estCochee(id: number): boolean {
    return this.selection().has(id);
  }

  protected basculer(id: number): void {
    this.selection.update((s) => {
      const copie = new Set(s);
      if (copie.has(id)) copie.delete(id);
      else copie.add(id);
      return copie;
    });
  }

  protected enregistrerCompetences(): void {
    const p = this.profil();
    if (!p) return;
    this.envoiCompetences.set(true);
    this.etudiantService.definirCompetences(p.id, [...this.selection()]).subscribe({
      next: (maj) => {
        this.profil.set(maj);
        this.envoiCompetences.set(false);
        this.toast.success('Compétences enregistrées.');
      },
      error: (e: ApiError) => {
        this.envoiCompetences.set(false);
        this.toast.error(e.message);
      },
    });
  }

  /* ------------------------------- CV ------------------------------- */

  protected choisirFichier(evenement: Event): void {
    const champ = evenement.target as HTMLInputElement;
    const fichier = champ.files?.[0];
    const p = this.profil();
    if (!fichier || !p) return;
    this.envoiCv.set(true);
    this.etudiantService.ajouterCv(p.id, fichier).subscribe({
      next: (maj) => {
        this.profil.set(maj);
        this.envoiCv.set(false);
        champ.value = '';
        this.toast.success('CV enregistré.');
      },
      error: (e: ApiError) => {
        this.envoiCv.set(false);
        champ.value = '';
        this.toast.error(e.message);
      },
    });
  }

  protected telechargerCv(): void {
    const p = this.profil();
    if (!p) return;
    this.etudiantService.telechargerCv(p.id).subscribe({
      next: (blob) => telechargerFichier(blob, `CV-${p.prenom}-${p.nom}.pdf`),
      error: (e: ApiError) => this.toast.error(e.message),
    });
  }

  protected supprimerCv(): void {
    const p = this.profil();
    if (!p || !window.confirm('Supprimer votre CV ?')) return;
    this.etudiantService.supprimerCv(p.id).subscribe({
      next: () => {
        this.profil.set({ ...p, cvPath: null });
        this.toast.success('CV supprimé.');
      },
      error: (e: ApiError) => this.toast.error(e.message),
    });
  }
}
