import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { APP_CONFIG } from '../config/app-config';
import { Role } from '../models/enums';
import { AuthResponse, SessionUser } from '../models/models';

const CLE_SESSION = 'stageflow_session';

/** Ce qui est gardé dans le navigateur (localStorage) entre deux visites. */
interface SessionStockee {
  token: string;
  /** Instant d'expiration du jeton, en millisecondes (Date.now()). */
  expireLe: number;
  utilisateur: SessionUser;
}

/**
 * Gestion de l'utilisateur connecté (connexion réelle par JWT).
 *
 * Le jeton est obtenu par POST /api/auth/login, gardé dans le localStorage
 * et ajouté à chaque requête par authInterceptor.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly _session = signal<SessionStockee | null>(this.lireSession());

  /** Utilisateur connecté (ou null). */
  readonly user = computed(() => this._session()?.utilisateur ?? null);
  readonly estConnecte = computed(() => this._session() !== null);
  readonly role = computed<Role | null>(() => this._session()?.utilisateur.role ?? null);

  /** POST /api/auth/login : 401 si les identifiants sont faux, 403 si le compte est désactivé. */
  connecter(email: string, motDePasse: string): Observable<SessionUser> {
    return this.http
      .post<AuthResponse>(`${APP_CONFIG.apiUrl}/auth/login`, { email: email.trim(), motDePasse })
      .pipe(
        tap((reponse) => {
          const session: SessionStockee = {
            token: reponse.token,
            expireLe: Date.now() + reponse.expiresIn * 1000,
            utilisateur: reponse.utilisateur,
          };
          this._session.set(session);
          this.ecrireSession(session);
        }),
        map((reponse) => reponse.utilisateur),
      );
  }

  /** Jeton à envoyer au Backend (null si absent ou expiré : la session est alors fermée). */
  token(): string | null {
    const session = this._session();
    if (!session) return null;
    if (Date.now() >= session.expireLe) {
      this.deconnecter();
      return null;
    }
    return session.token;
  }

  deconnecter(): void {
    this._session.set(null);
    try {
      localStorage.removeItem(CLE_SESSION);
    } catch {
      /* stockage indisponible : rien à faire */
    }
  }

  /** Page d'accueil de l'espace correspondant au rôle connecté. */
  urlAccueil(): string {
    switch (this.role()) {
      case 'ETUDIANT':
        return '/etudiant';
      case 'ENTREPRISE':
        return '/entreprise';
      case 'ADMIN':
        return '/admin';
      default:
        return '/';
    }
  }

  /* ----------------------------- interne ----------------------------- */

  private lireSession(): SessionStockee | null {
    try {
      const brut = localStorage.getItem(CLE_SESSION);
      if (!brut) return null;
      const session = JSON.parse(brut) as SessionStockee;
      const valide =
        !!session &&
        typeof session.token === 'string' &&
        typeof session.expireLe === 'number' &&
        !!session.utilisateur &&
        typeof session.utilisateur.id === 'number';
      if (!valide || Date.now() >= session.expireLe) {
        localStorage.removeItem(CLE_SESSION);
        return null;
      }
      return session;
    } catch {
      return null;
    }
  }

  private ecrireSession(session: SessionStockee): void {
    try {
      localStorage.setItem(CLE_SESSION, JSON.stringify(session));
    } catch {
      /* stockage indisponible : la session ne survivra pas au rechargement */
    }
  }
}
