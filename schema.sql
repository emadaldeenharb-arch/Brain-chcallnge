-- Brain Challenge – تحدي العقل | PostgreSQL Schema (v1.0)
-- Supports 6 languages: ar, en, fr, zh, es, ru
-- Supports modes: daily, quick, museum, survival, time_attack

CREATE TABLE players (
  id VARCHAR(36) PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  display_name VARCHAR(100) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  password_hash TEXT NOT NULL,
  level INT NOT NULL DEFAULT 1,
  xp INT NOT NULL DEFAULT 0,
  coins INT NOT NULL DEFAULT 0,
  platform VARCHAR(20) NOT NULL CHECK (platform IN ('web', 'android')),
  language VARCHAR(5) NOT NULL DEFAULT 'ar' CHECK (language IN ('ar', 'en', 'fr', 'zh', 'es', 'ru')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE museum_halls (
  id VARCHAR(50) PRIMARY KEY,
  name_ar VARCHAR(120) NOT NULL,
  name_en VARCHAR(120) NOT NULL,
  name_fr VARCHAR(120),
  name_zh VARCHAR(120),
  name_es VARCHAR(120),
  name_ru VARCHAR(120),
  description_ar TEXT,
  description_en TEXT,
  description_fr TEXT,
  description_zh TEXT,
  description_es TEXT,
  description_ru TEXT,
  display_order INT NOT NULL DEFAULT 0
);

CREATE TABLE museum_artifacts (
  id VARCHAR(50) PRIMARY KEY,
  hall_id VARCHAR(50) NOT NULL REFERENCES museum_halls(id) ON DELETE CASCADE,
  name_ar VARCHAR(150) NOT NULL,
  name_en VARCHAR(150) NOT NULL,
  name_fr VARCHAR(150),
  name_zh VARCHAR(150),
  name_es VARCHAR(150),
  name_ru VARCHAR(150),
  era_ar VARCHAR(120),
  era_en VARCHAR(120),
  era_fr VARCHAR(120),
  era_zh VARCHAR(120),
  era_es VARCHAR(120),
  era_ru VARCHAR(120),
  summary_ar TEXT,
  summary_en TEXT,
  summary_fr TEXT,
  summary_zh TEXT,
  summary_es TEXT,
  summary_ru TEXT,
  media_path TEXT,
  is_default_unlocked BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE questions (
  id VARCHAR(50) PRIMARY KEY,
  category VARCHAR(50) NOT NULL,
  difficulty VARCHAR(20) NOT NULL CHECK (difficulty IN ('easy', 'medium', 'hard')),
  prompt_ar TEXT NOT NULL,
  prompt_en TEXT NOT NULL,
  prompt_fr TEXT,
  prompt_zh TEXT,
  prompt_es TEXT,
  prompt_ru TEXT,
  options_ar JSONB NOT NULL,
  options_en JSONB NOT NULL,
  options_fr JSONB,
  options_zh JSONB,
  options_es JSONB,
  options_ru JSONB,
  correct_option_index SMALLINT NOT NULL,
  time_limit_sec SMALLINT NOT NULL DEFAULT 20,
  points INT NOT NULL DEFAULT 50,
  artifact_id VARCHAR(50) REFERENCES museum_artifacts(id) ON DELETE SET NULL
);

CREATE TABLE game_sessions (
  id VARCHAR(36) PRIMARY KEY,
  player_id VARCHAR(36) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
  mode VARCHAR(30) NOT NULL CHECK (mode IN ('daily', 'quick', 'museum', 'survival', 'time_attack')),
  status VARCHAR(20) NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'completed', 'abandoned')),
  score INT NOT NULL DEFAULT 0,
  xp_earned INT NOT NULL DEFAULT 0,
  lives_remaining SMALLINT,
  time_bonus_sec INT DEFAULT 0,
  started_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  finished_at TIMESTAMPTZ
);

CREATE TABLE session_answers (
  id BIGSERIAL PRIMARY KEY,
  session_id VARCHAR(36) NOT NULL REFERENCES game_sessions(id) ON DELETE CASCADE,
  question_id VARCHAR(50) NOT NULL REFERENCES questions(id),
  selected_option_index SMALLINT NOT NULL,
  is_correct BOOLEAN NOT NULL,
  points_awarded INT NOT NULL DEFAULT 0,
  answered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (session_id, question_id)
);

CREATE TABLE player_artifact_visits (
  player_id VARCHAR(36) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
  artifact_id VARCHAR(50) NOT NULL REFERENCES museum_artifacts(id) ON DELETE CASCADE,
  visited_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (player_id, artifact_id)
);

CREATE TABLE achievements (
  id VARCHAR(50) PRIMARY KEY,
  title_ar VARCHAR(120) NOT NULL,
  title_en VARCHAR(120) NOT NULL,
  title_fr VARCHAR(120),
  title_zh VARCHAR(120),
  title_es VARCHAR(120),
  title_ru VARCHAR(120),
  description_ar TEXT,
  description_en TEXT,
  description_fr TEXT,
  description_zh TEXT,
  description_es TEXT,
  description_ru TEXT
);

CREATE TABLE player_achievements (
  player_id VARCHAR(36) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
  achievement_id VARCHAR(50) NOT NULL REFERENCES achievements(id) ON DELETE CASCADE,
  unlocked_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (player_id, achievement_id)
);

CREATE TABLE galleries (
  id VARCHAR(36) PRIMARY KEY,
  player_id VARCHAR(36) NOT NULL REFERENCES players(id) ON DELETE CASCADE,
  title VARCHAR(150) NOT NULL,
  theme VARCHAR(50) NOT NULL,
  privacy VARCHAR(20) NOT NULL DEFAULT 'public' CHECK (privacy IN ('public', 'friends', 'private')),
  items JSONB NOT NULL DEFAULT '[]'::jsonb,
  likes_count INT NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_questions_category ON questions(category, difficulty);
CREATE INDEX idx_sessions_player ON game_sessions(player_id, status);
CREATE INDEX idx_players_xp ON players(xp DESC);
CREATE INDEX idx_galleries_privacy ON galleries(privacy, likes_count DESC);
