import { Injectable, signal } from '@angular/core';

export type TypeToast = 'success' | 'error' | 'info';

export interface Toast {
  id: number;
  type: TypeToast;
  message: string;
}

/** Petites notifications temporaires affichées en bas de l'écran. */
@Injectable({ providedIn: 'root' })
export class ToastService {
  private prochainId = 1;
  readonly toasts = signal<Toast[]>([]);

  success(message: string): void {
    this.afficher('success', message);
  }

  error(message: string): void {
    this.afficher('error', message, 6000);
  }

  info(message: string): void {
    this.afficher('info', message);
  }

  fermer(id: number): void {
    this.toasts.update((liste) => liste.filter((t) => t.id !== id));
  }

  private afficher(type: TypeToast, message: string, dureeMs = 4000): void {
    const id = this.prochainId++;
    this.toasts.update((liste) => [...liste, { id, type, message }]);
    setTimeout(() => this.fermer(id), dureeMs);
  }
}
