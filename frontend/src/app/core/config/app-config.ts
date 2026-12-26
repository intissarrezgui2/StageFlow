/**
 * Configuration centrale du Frontend StageFlow.
 * C'est le seul endroit à modifier pour changer l'adresse du Backend.
 */
export interface AppConfig {
  /** Adresse de l'API Spring Boot (tous les endpoints commencent par /api). */
  apiUrl: string;
}

export const APP_CONFIG: AppConfig = {
  apiUrl: 'http://localhost:8080/api',
};
