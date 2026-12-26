import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ApiError } from '../../../core/models/api-error';
import { Competence, OffreStage, ParamsPage } from '../../../core/models/models';
import { CompetenceService } from '../../../core/services/competence.service';
import { OffreService } from '../../../core/services/offre.service';
import { nombreOuNull } from '../../../core/utils/formulaires';
import { OffreCarte } from '../../../shared/components/offre-carte/offre-carte';
import { Pagination } from '../../../shared/components/pagination/pagination';

interface Tri {
  libelle: string;
  tri: NonNullable<ParamsPage['tri']>;
  ordre: NonNullable<ParamsPage['ordre']>;
}

/** Options de tri proposées à l'utilisateur (envoyées au Backend dans `tri` et `ordre`). */
const TRIS: Record<string, Tri> = {
  recent: { libelle: 'Les plus récentes', tri: 'id', ordre: 'desc' },
  limite: { libelle: 'Date limite proche', tri: 'dateLimite', ordre: 'asc' },
  titre: { libelle: 'Titre (A → Z)', tri: 'titre', ordre: 'asc' },
  dureeCourte: { libelle: 'Durée la plus courte', tri: 'duree', ordre: 'asc' },
  dureeLongue: { libelle: 'Durée la plus longue', tri: 'duree', ordre: 'desc' },
};

const TAILLE_PAGE = 6;

/** Liste publique des offres : recherche, filtres, tri et pagination côté Backend. */
@Component({
  selector: 'app-offres',
  imports: [ReactiveFormsModule, OffreCarte, Pagination],
  templateUrl: './offres.html',
})
export class Offres implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly offreService = inject(OffreService);
  private readonly competenceService = inject(CompetenceService);

  protected readonly options = Object.entries(TRIS).map(([valeur, t]) => ({ valeur, libelle: t.libelle }));
  protected readonly competences = signal<Competence[]>([]);
  protected readonly offres = signal<OffreStage[]>([]);
  protected readonly page = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly total = signal(0);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');

  protected readonly form = this.fb.group({
    domaine: '',
    localisation: '',
    competenceId: '',
    tri: 'recent',
  });

  ngOnInit(): void {
    this.competenceService.getAll().subscribe({
      next: (liste) => this.competences.set(liste),
      error: () => this.competences.set([]),
    });
    this.charger(0);
  }

  protected rechercher(): void {
    this.charger(0);
  }

  protected reinitialiser(): void {
    this.form.reset();
    this.charger(0);
  }

  protected charger(page: number): void {
    const v = this.form.getRawValue();
    const choix = TRIS[v.tri] ?? TRIS['recent'];
    this.chargement.set(true);
    this.erreur.set('');
    this.offreService
      .rechercher(
        { domaine: v.domaine, localisation: v.localisation, competenceId: nombreOuNull(v.competenceId) },
        { page, size: TAILLE_PAGE, tri: choix.tri, ordre: choix.ordre },
      )
      .subscribe({
        next: (resultat) => {
          this.offres.set(resultat.elements);
          this.page.set(resultat.page);
          this.totalPages.set(resultat.totalPages);
          this.total.set(resultat.total);
          this.chargement.set(false);
        },
        error: (e: ApiError) => {
          this.erreur.set(e.message);
          this.chargement.set(false);
        },
      });
  }
}
