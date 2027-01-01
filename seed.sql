-- Brain Challenge – تحدي العقل | Initial Seed Data (v1.0)

INSERT INTO museum_halls (id, name_ar, name_en, description_ar, description_en, display_order) VALUES
  ('hall_old_kingdom', 'قاعة الدولة القديمة', 'Old Kingdom Hall', 'استكشف أهرامات ومآثر عصر بناة الأهرامات.', 'Explore pyramids and monuments of the pyramid builders era.', 1),
  ('hall_new_kingdom', 'قاعة الدولة الحديثة', 'New Kingdom Hall', 'كنوز توت عنخ آمون ورمسيس الثاني ومجد مصر القديمة.', 'Treasures of Tutankhamun, Ramesses II, and Egypt''s golden age.', 2)
ON CONFLICT (id) DO NOTHING;

INSERT INTO museum_artifacts (id, hall_id, name_ar, name_en, era_ar, era_en, summary_ar, summary_en, media_path, is_default_unlocked) VALUES
  ('art_004', 'hall_old_kingdom', 'هرم زوسر المدرج', 'Step Pyramid of Djoser', 'الأسرة الثالثة - الدولة القديمة', '3rd Dynasty - Old Kingdom', 'أول بناء حجري ضخم في التاريخ، صممه المهندس إمحوتب.', 'The first colossal stone structure in history, designed by Imhotep.', '/museum/djoser.jpg', TRUE),
  ('art_tut_mask', 'hall_new_kingdom', 'قناع توت عنخ آمون الذهبي', 'Golden Mask of Tutankhamun', 'الأسرة الثامنة عشرة - الدولة الحديثة', '18th Dynasty - New Kingdom', 'أيقونة الفن المصري القديم المصنوعة من الذهب الخالص والأحجار الكريمة.', 'Icon of ancient Egyptian art crafted from solid gold and semi-precious stones.', '/museum/tut_mask.jpg', FALSE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO questions (id, category, difficulty, prompt_ar, prompt_en, options_ar, options_en, correct_option_index, time_limit_sec, points, artifact_id) VALUES
  ('q_9001', 'egyptian_museum', 'medium', 'في أي عصر تم بناء هرم زوسر المدرج؟', 'In which era was the Step Pyramid of Djoser built?', '["الدولة القديمة","الدولة الوسطى","الدولة الحديثة","العصر المتأخر"]'::jsonb, '["Old Kingdom","Middle Kingdom","New Kingdom","Late Period"]'::jsonb, 0, 20, 50, 'art_004'),
  ('q_9002', 'egyptian_museum', 'easy', 'من هو المهندس المعماري الذي صمم هرم زوسر المدرج؟', 'Who was the architect who designed the Step Pyramid of Djoser?', '["إمحوتب","أمنحتب","سننموت","حم إيونو"]'::jsonb, '["Imhotep","Amenhotep","Senenmut","Hemiunu"]'::jsonb, 0, 15, 40, 'art_004')
ON CONFLICT (id) DO NOTHING;

INSERT INTO achievements (id, title_ar, title_en, description_ar, description_en) VALUES
  ('museum_explorer', 'مستكشف المتحف', 'Museum Explorer', 'زيارة أول قطعة أثرية في المتحف المصري التفاعلي.', 'Visit your first artifact in the Interactive Egyptian Museum.'),
  ('streak_7', 'تحدي السبعة أيام', '7-Day Streak', 'إكمال التحدي اليومي لمدة 7 أيام متتالية.', 'Complete the daily challenge for 7 consecutive days.')
ON CONFLICT (id) DO NOTHING;
