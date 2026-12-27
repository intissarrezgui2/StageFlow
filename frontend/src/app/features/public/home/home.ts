import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { OffreStage } from '../../../core/models/models';
import { AuthService } from '../../../core/services/auth.service';
import { OffreService } from '../../../core/services/offre.service';
import { OffreCarte } from '../../../shared/components/offre-carte/offre-carte';

/** Page d'accueil : présentation + dernières offres publiées (données réelles du Backend). */
@Component({
  selector: 'app-home',
  imports: [RouterLink, OffreCarte],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit {
  private readonly offreService = inject(OffreService);
  protected readonly auth = inject(AuthService);

  protected readonly offres = signal<OffreStage[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');

  ngOnInit(): void {
    this.offreService
      .rechercher({}, { page: 0, size: 3, tri: 'id', ordre: 'desc' })
      .subscribe({
        next: (page) => {
          this.offres.set(page.elements);
          this.chargement.set(false);
        },
        error: (e: ApiError) => {
          this.erreur.set(e.message);
          this.chargement.set(false);
        },
      });
  }
}
