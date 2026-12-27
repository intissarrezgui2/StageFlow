import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiError } from '../../../core/models/api-error';
import { Competence } from '../../../core/models/models';
import { CompetenceService } from '../../../core/services/competence.service';
import { ToastService } from '../../../core/services/toast.service';

/** Catalogue des compétences : liste et ajout (POST /api/competences, admin). */
@Component({
  selector: 'app-competences-admin',
  imports: [ReactiveFormsModule],
  templateUrl: './competences.html',
})
export class CompetencesAdmin implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly competenceService = inject(CompetenceService);
  private readonly toast = inject(ToastService);

  protected readonly competences = signal<Competence[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');
  protected readonly envoi = signal(false);
  protected readonly form = this.fb.group({ nom: ['', [Validators.required]] });

  ngOnInit(): void {
    this.competenceService.getAll().subscribe({
      next: (liste) => {
        this.competences.set(liste);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }

  protected ajouter(): void {
    const nom = this.form.controls.nom.value.trim();
    if (!nom) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.competenceService.creer(nom).subscribe({
      next: (c) => {
        this.competences.update((l) => [...l, c].sort((a, b) => a.nom.localeCompare(b.nom)));
        this.form.reset();
        this.envoi.set(false);
        this.toast.success(`Compétence « ${c.nom} » ajoutée.`);
      },
      error: (e: ApiError) => {
        this.envoi.set(false);
        this.toast.error(e.message);
      },
    });
  }
}
