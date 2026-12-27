import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiError } from '../../../core/models/api-error';
import { COULEUR_STATUT_VERIFICATION, LABEL_STATUT_VERIFICATION } from '../../../core/models/enums';
import { Entreprise } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { ToastService } from '../../../core/services/toast.service';
import { MOTIF_SITE_WEB, champInvalide, nullSiVide } from '../../../core/utils/formulaires';
import { Badge } from '../../../shared/components/badge/badge';

/** Profil de l'entreprise (PUT /api/entreprises/{id}). */
@Component({
  selector: 'app-profil-entreprise',
  imports: [ReactiveFormsModule, Badge],
  templateUrl: './profil.html',
})
export class ProfilEntreprisePage implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly invalide = champInvalide;
  protected readonly libelleVerif = LABEL_STATUT_VERIFICATION;
  protected readonly couleurVerif = COULEUR_STATUT_VERIFICATION;
  protected readonly profil = signal<Entreprise | null>(null);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly envoi = signal(false);
  protected readonly erreursServeur = signal<Record<string, string>>({});

  protected readonly form = this.fb.group({
    nom: ['', [Validators.required]],
    prenom: ['', [Validators.required]],
    nomEntreprise: ['', [Validators.required]],
    secteur: [''],
    localisation: [''],
    siteWeb: ['', [Validators.pattern(MOTIF_SITE_WEB)]],
    description: ['', [Validators.maxLength(255)]],
  });

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    this.entrepriseService.getById(utilisateur.id).subscribe({
      next: (e) => {
        this.appliquer(e);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  private appliquer(e: Entreprise): void {
    this.profil.set(e);
    this.form.reset({
      nom: e.nom,
      prenom: e.prenom,
      nomEntreprise: e.nomEntreprise ?? '',
      secteur: e.secteur ?? '',
      localisation: e.localisation ?? '',
      siteWeb: e.siteWeb ?? '',
      description: e.description ?? '',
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
    this.entrepriseService
      .modifier(p.id, {
        nom: v.nom.trim(),
        prenom: v.prenom.trim(),
        nomEntreprise: v.nomEntreprise.trim(),
        secteur: nullSiVide(v.secteur),
        localisation: nullSiVide(v.localisation),
        siteWeb: nullSiVide(v.siteWeb),
        description: nullSiVide(v.description),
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
}
