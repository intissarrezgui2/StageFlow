import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LABEL_TYPE_STAGE } from '../../../core/models/enums';
import { OffreStage } from '../../../core/models/models';

/** Carte d'une offre dans la liste publique. */
@Component({
  selector: 'app-offre-carte',
  imports: [RouterLink, DatePipe],
  templateUrl: './offre-carte.html',
})
export class OffreCarte {
  readonly offre = input.required<OffreStage>();
  protected readonly libelleType = LABEL_TYPE_STAGE;
}
