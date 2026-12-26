import { Component, inject } from '@angular/core';
import { ToastService } from '../../../core/services/toast.service';

/** Affiche les notifications du ToastService. Placé une seule fois dans app.html. */
@Component({
  selector: 'app-toast',
  templateUrl: './toast.html',
  styleUrl: './toast.css',
})
export class Toast {
  protected readonly toastService = inject(ToastService);
}
