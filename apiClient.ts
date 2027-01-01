// Brain Challenge (تحدي العقل) — Web API Client (TypeScript / Fetch)
// Base URL: /api/v1

export type SupportedLanguage = 'ar' | 'en' | 'fr' | 'zh' | 'es' | 'ru';
export type Platform = 'web' | 'android';
export type GameMode = 'daily' | 'quick' | 'museum' | 'survival' | 'time_attack';
export type SessionStatus = 'active' | 'finished' | 'abandoned';
export type LeaderboardScope = 'global' | 'weekly' | 'museum';

export interface Player {
  id: string;
  username: string;
  displayName: string;
  email?: string;
  level: number;
  xp: number;
  coins: number;
  platform: Platform;
  language?: SupportedLanguage;
  badges: string[];
}

export interface AuthResponse {
  token: string;
  player: Player;
}

export interface Question {
  id: string;
  category: string;
  difficulty: 'easy' | 'medium' | 'hard';
  prompt: string;
  options: string[];
  correctOptionIndex?: number;
  timeLimitSec: number;
  points: number;
  artifactId?: string;
}

export interface Session {
  id: string;
  mode: GameMode;
  status: SessionStatus;
  score: number;
  questions: Question[];
  createdAt?: string;
}

export interface AnswerResponse {
  correct: boolean;
  pointsAwarded: number;
  totalScore: number;
  correctOptionIndex?: number;
}

export interface SessionSummary {
  sessionId: string;
  totalScore: number;
  xpEarned: number;
  coinsEarned: number;
  correctCount: number;
  totalQuestions: number;
}

export interface MuseumHall {
  id: string;
  name: string;
  description?: string;
  displayOrder: number;
}

export interface MuseumArtifact {
  id: string;
  hallId: string;
  name: string;
  era?: string;
  summary?: string;
  mediaPath?: string;
  interactiveQuizIds: string[];
  isUnlocked: boolean;
}

export interface LeaderboardEntry {
  rank: number;
  playerId: string;
  displayName: string;
  score: number;
  level: number;
}

export interface Achievement {
  id: string;
  title: string;
  description: string;
  unlocked: boolean;
  unlockedAt?: string;
}

export class BrainChallengeApiClient {
  private baseUrl: string;
  private token: string | null = null;
  private language: SupportedLanguage = 'ar';

  constructor(baseUrl = '/api/v1') {
    this.baseUrl = baseUrl.replace(/\$/, '');
  }

  setToken(token: string | null): void {
    this.token = token;
  }

  setLanguage(lang: SupportedLanguage): void {
    this.language = lang;
  }

  private async request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const headers = new Headers(options.headers);
    headers.set('Content-Type', 'application/json; charset=utf-8');
    headers.set('Accept-Language', this.language);
    if (this.token) {
      headers.set('Authorization', `Bearer ${this.token}`);
    }

    const response = await fetch(`${this.baseUrl}${path}`, {
      ...options,
      headers,
    });

    if (!response.ok) {
      const errorText = await response.text().catch(() => '');
      throw new Error(`API Error ${response.status}: ${errorText || response.statusText}`);
    }

    return response.json() as Promise<T>;
  }

  // 1. Auth & Players
  register(payload: { username: string; displayName: string; email: string; password: string; platform?: Platform; language?: SupportedLanguage }): Promise<AuthResponse> {
    return this.request<AuthResponse>('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ ...payload, platform: payload.platform ?? 'web', language: payload.language ?? this.language }),
    });
  }

  login(payload: { email: string; password: string }): Promise<AuthResponse> {
    return this.request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  }

  getMe(): Promise<Player> {
    return this.request<Player>('/players/me');
  }

  updateMe(payload: Partial<Pick<Player, 'displayName' | 'language' | 'platform'>>): Promise<Player> {
    return this.request<Player>('/players/me', {
      method: 'PATCH',
      body: JSON.stringify(payload),
    });
  }

  // 2. Sessions & Gameplay
  createSession(payload: { mode: GameMode; hallId?: string; artifactId?: string }): Promise<Session> {
    return this.request<Session>('/sessions', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  }

  getSession(sessionId: string): Promise<Session> {
    return this.request<Session>(`/sessions/${encodeURIComponent(sessionId)}`);
  }

  submitAnswer(sessionId: string, payload: { questionId: string; selectedOptionIndex: number; elapsedSec?: number }): Promise<AnswerResponse> {
    return this.request<AnswerResponse>(`/sessions/${encodeURIComponent(sessionId)}/answers`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  }

  finishSession(sessionId: string): Promise<SessionSummary> {
    return this.request<SessionSummary>(`/sessions/${encodeURIComponent(sessionId)}/finish`, {
      method: 'POST',
    });
  }

  // 3. Egyptian Museum
  getMuseumHalls(): Promise<MuseumHall[]> {
    return this.request<MuseumHall[]>('/museum/halls');
  }

  getHallArtifacts(hallId: string): Promise<MuseumArtifact[]> {
    return this.request<MuseumArtifact[]>(`/museum/halls/${encodeURIComponent(hallId)}/artifacts`);
  }

  getArtifact(artifactId: string): Promise<MuseumArtifact> {
    return this.request<MuseumArtifact>(`/museum/artifacts/${encodeURIComponent(artifactId)}`);
  }

  visitArtifact(artifactId: string): Promise<{ visited: boolean; xpAwarded?: number }> {
    return this.request(`/museum/artifacts/${encodeURIComponent(artifactId)}/visit`, {
      method: 'POST',
    });
  }

  // 4. Leaderboard & Achievements
  getLeaderboard(scope: LeaderboardScope = 'global'): Promise<LeaderboardEntry[]> {
    return this.request<LeaderboardEntry[]>(`/leaderboard?scope=${encodeURIComponent(scope)}`);
  }

  getAchievements(): Promise<Achievement[]> {
    return this.request<Achievement[]>('/achievements');
  }
}

export const apiClient = new BrainChallengeApiClient();
