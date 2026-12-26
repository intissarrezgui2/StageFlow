import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiError } from '../../../core/models/api-error';
import { StatistiquesAdmin } from '../../../core/models/models';
import { AdminService } from '../../../core/services/admin.service';

/** Tableau de bord admin : GET /api/admin/statistiques. */
@Component({
  selector: 'app-dashboard-admin',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
})
export class DashboardAdmin implements OnInit {
  private readonly adminService = inject(AdminService);

  protected readonly stats = signal<StatistiquesAdmin | null>(null);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal('');

  ngOnInit(): void {
    this.adminService.statistiques().subscribe({
      next: (s) => {
        this.stats.set(s);
        this.chargement.set(false);
      },
      error: (e: ApiError) => {
        this.erreur.set(e.message);
        this.chargement.set(false);
      },
    });
  }
}
