import { Component, input, output } from '@angular/core';

/** Boutons « Précédent / Suivant ». `page` commence à 0 (comme le Backend). */
@Component({
  selector: 'app-pagination',
  templateUrl: './pagination.html',
})
export class Pagination {
  readonly page = input.required<number>();
  readonly totalPages = input.required<number>();
  readonly total = input<number>(0);
  readonly changer = output<number>();

  protected aller(page: number): void {
    this.changer.emit(page);
  }
}
