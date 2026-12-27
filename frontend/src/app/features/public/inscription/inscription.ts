import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { EtudiantService } from '../../../core/services/etudiant.service';
import { ToastService } from '../../../core/services/toast.service';
import {
  MOTIF_SITE_WEB,
  MOTIF_TELEPHONE,
  champInvalide,
  nullSiVide,
} from '../../../core/utils/formulaires';

type TypeCompte = 'ETUDIANT' | 'ENTREPRISE';

/** Inscription publique : POST /api/etudiants ou POST /api/entreprises. */
@Component({
  selector: 'app-inscription',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './inscription.html',
})
export class Inscription {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly etudiantService = inject(EtudiantService);
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly invalide = champInvalide;
  protected readonly type = signal<TypeCompte>('ETUDIANT');
  protected readonly envoi = signal(false);
  protected readonly erreur = signal('');
  /** Messages par champ renvoyés par le Backend (erreur 400 de validation). */
  protected readonly erreursServeur = signal<Record<string, string>>({});

  protected readonly formEtudiant = this.fb.group({
    nom: ['', [Validators.required]],
    prenom: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    formation: [''],
    etablissement: [''],
    niveau: [''],
    ville: [''],
    telephone: ['', [Validators.pattern(MOTIF_TELEPHONE)]],
  });

  protected readonly formEntreprise = this.fb.group({
    nom: ['', [Validators.required]],
    prenom: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    nomEntreprise: ['', [Validators.required]],
    secteur: [''],
    localisation: [''],
    siteWeb: ['', [Validators.pattern(MOTIF_SITE_WEB)]],
    description: ['', [Validators.maxLength(255)]],
  });

  protected choisir(type: TypeCompte): void {
    this.type.set(type);
    this.erreur.set('');
    this.erreursServeur.set({});
  }

  protected inscrireEtudiant(): void {
    if (this.formEtudiant.invalid) {
      this.formEtudiant.markAllAsTouched();
      return;
    }
    const v = this.formEtudiant.getRawValue();
    this.debut();
    this.etudiantService
      .creer({
        nom: v.nom.trim(),
        prenom: v.prenom.trim(),
        email: v.email.trim(),
        motDePasse: v.motDePasse,
        formation: nullSiVide(v.formation),
        etablissement: nullSiVide(v.etablissement),
        niveau: nullSiVide(v.niveau),
        ville: nullSiVide(v.ville),
        telephone: nullSiVide(v.telephone),
      })
      .subscribe({
        next: () => this.succes('Compte étudiant créé. Vous pouvez vous connecter.'),
        error: (e: ApiError) => this.echec(e),
      });
  }

  protected inscrireEntreprise(): void {
    if (this.formEntreprise.invalid) {
      this.formEntreprise.markAllAsTouched();
      return;
    }
    const v = this.formEntreprise.getRawValue();
    this.debut();
    this.entrepriseService
      .creer({
        nom: v.nom.trim(),
        prenom: v.prenom.trim(),
        email: v.email.trim(),
        motDePasse: v.motDePasse,
        nomEntreprise: v.nomEntreprise.trim(),
        secteur: nullSiVide(v.secteur),
        localisation: nullSiVide(v.localisation),
        siteWeb: nullSiVide(v.siteWeb),
        description: nullSiVide(v.description),
      })
      .subscribe({
        next: () =>
          this.succes(
            "Compte entreprise créé. Vous pourrez publier des offres une fois votre entreprise vérifiée par l'administrateur.",
          ),
        error: (e: ApiError) => this.echec(e),
      });
  }

  private debut(): void {
    this.envoi.set(true);
    this.erreur.set('');
    this.erreursServeur.set({});
  }

  private succes(message: string): void {
    this.toast.success(message);
    void this.router.navigateByUrl('/connexion');
  }

  private echec(e: ApiError): void {
    this.erreur.set(e.message);
    this.erreursServeur.set(e.errors);
    this.envoi.set(false);
  }
}
