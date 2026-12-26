import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { champInvalide } from '../../../core/utils/formulaires';

/** Page de connexion : POST /api/auth/login puis redirection vers l'espace du rôle. */
@Component({
  selector: 'app-connexion',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.html',
})
export class Connexion {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly toast = inject(ToastService);

  protected readonly invalide = champInvalide;
  protected readonly envoi = signal(false);
  protected readonly erreur = signal('');

  protected readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required]],
  });

  protected soumettre(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoi.set(true);
    this.erreur.set('');
    const { email, motDePasse } = this.form.getRawValue();
    this.auth.connecter(email, motDePasse).subscribe({
      next: (utilisateur) => {
        this.toast.success(`Bienvenue ${utilisateur.prenom} !`);
        const retour = this.route.snapshot.queryParamMap.get('retour');
        const sure = retour !== null && retour.startsWith('/') && !retour.startsWith('//');
        void this.router.navigateByUrl(sure ? retour : this.auth.urlAccueil());
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.envoi.set(false);
      },
    });
  }
}
