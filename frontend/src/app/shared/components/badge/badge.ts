import { Component, input } from '@angular/core';
import { CouleurBadge } from '../../../core/models/enums';

/** Pastille colorée pour afficher un statut : <app-badge texte="Publiée" couleur="success" /> */
@Component({
  selector: 'app-badge',
  template: `<span [class]="'badge badge-' + couleur()">{{ texte() }}</span>`,
})
export class Badge {
  readonly texte = input.required<string>();
  readonly couleur = input<CouleurBadge>('neutral');
}
