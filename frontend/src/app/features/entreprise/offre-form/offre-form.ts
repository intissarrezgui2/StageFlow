import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin, of, switchMap } from 'rxjs';
import { ApiError } from '../../../core/models/api-error';
import { OPTIONS_TYPE_STAGE, TypeStage } from '../../../core/models/enums';
import { Competence, Entreprise, OffreStage } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { CompetenceService } from '../../../core/services/competence.service';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { OffreService } from '../../../core/services/offre.service';
import { ToastService } from '../../../core/services/toast.service';
import { champInvalide, nombreOuNull, nullSiVide } from '../../../core/utils/formulaires';

/** Création (/entreprise/offres/nouvelle) et modification (/entreprise/offres/:id/modifier) d'une offre. */
@Component({
  selector: 'app-offre-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './offre-form.html',
})
export class OffreForm implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly offreService = inject(OffreService);
  private readonly competenceService = inject(CompetenceService);
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly invalide = champInvalide;
  protected readonly typesStage = OPTIONS_TYPE_STAGE;
  protected readonly toutesCompetences = signal<Competence[]>([]);
  protected readonly selection = signal<Set<number>>(new Set());
  protected readonly entreprise = signal<Entreprise | null>(null);
  protected readonly offreId = signal<number | null>(null);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly envoi = signal(false);
  protected readonly erreursServeur = signal<Record<string, string>>({});

  protected readonly form = this.fb.group({
    titre: ['', [Validators.required, Validators.maxLength(255)]],
    description: [''],
    domaine: [''],
    typeStage: [''],
    duree: ['', [Validators.min(1)]],
    localisation: [''],
    dateLimite: [''],
  });

  ngOnInit(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    const idParam = this.route.snapshot.paramMap.get('id');
    const id = idParam ? Number(idParam) : null;
    this.offreId.set(id);

    forkJoin({
      competences: this.competenceService.getAll(),
      entreprise: this.entrepriseService.getById(utilisateur.id),
      offre: id ? this.offreService.getById(id) : of(null),
    }).subscribe({
      next: ({ competences, entreprise, offre }) => {
        this.toutesCompetences.set(competences);
        this.entreprise.set(entreprise);
        if (offre) {
          if (offre.entreprise.id !== utilisateur.id) {
            this.erreur.set("Cette offre n'appartient pas à votre entreprise.");
          } else {
            this.remplir(offre);
          }
        }
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  private remplir(o: OffreStage): void {
    this.selection.set(new Set(o.competencesRequises.map((c) => c.id)));
    this.form.reset({
      titre: o.titre,
      description: o.description ?? '',
      domaine: o.domaine ?? '',
      typeStage: o.typeStage ?? '',
      duree: o.duree != null ? String(o.duree) : '',
      localisation: o.localisation ?? '',
      dateLimite: o.dateLimite ?? '',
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

  protected enregistrer(): void {
    const utilisateur = this.auth.user();
    if (!utilisateur) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const corps = {
      titre: v.titre.trim(),
      description: nullSiVide(v.description),
      domaine: nullSiVide(v.domaine),
      typeStage: (nullSiVide(v.typeStage) as TypeStage | null),
      duree: nombreOuNull(v.duree),
      localisation: nullSiVide(v.localisation),
      dateLimite: nullSiVide(v.dateLimite),
    };
    const id = this.offreId();
    const competenceIds = [...this.selection()];

    this.envoi.set(true);
    this.erreursServeur.set({});

    // Création : POST puis PUT des compétences. Modification : PUT puis PUT des compétences.
    const requete$ = id
      ? this.offreService.modifier(id, corps)
      : this.offreService.creer({ ...corps, entreprise: { id: utilisateur.id } });

    requete$.pipe(switchMap((offre) => this.offreService.definirCompetences(offre.id, competenceIds))).subscribe({
      next: () => {
        this.envoi.set(false);
        this.toast.success(
          id ? 'Offre modifiée.' : "Offre créée. Elle sera visible après validation par l'administrateur.",
        );
        this.router.navigateByUrl('/entreprise/offres');
      },
      error: (e: ApiError) => {
        this.envoi.set(false);
        this.erreursServeur.set(e.errors);
        this.toast.error(e.message);
      },
    });
  }
}
