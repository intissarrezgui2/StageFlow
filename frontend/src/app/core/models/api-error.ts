/**
 * Erreur "propre" renvoyée par l'intercepteur à toute l'application.
 * Les composants n'ont qu'à afficher `error.message`.
 * Pour une erreur de validation (400), `errors` contient le message de chaque champ.
 */
export class ApiError extends Error {
  constructor(
    public readonly status: number,
    message: string,
    public readonly errors: Record<string, string> = {},
  ) {
    super(message);
    this.name = 'ApiError';
  }
}
