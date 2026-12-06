-- AstroYorum: Supabase Migration - Remote App Config Table
-- Run this in your Supabase SQL editor or via Supabase CLI

CREATE TABLE IF NOT EXISTS app_config (
  key TEXT PRIMARY KEY,
  value JSONB NOT NULL,
  description TEXT,
  created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable read-only access for anonymous users
ALTER TABLE app_config ENABLE ROW LEVEL SECURITY;

DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname = 'public' AND tablename = 'app_config' AND policyname = 'Allow public read'
  ) THEN
    CREATE POLICY "Allow public read" ON app_config
      FOR SELECT USING (true);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname = 'public' AND tablename = 'app_config' AND policyname = 'Allow service role write'
  ) THEN
    CREATE POLICY "Allow service role write" ON app_config
      FOR ALL USING (auth.role() = 'service_role');
  END IF;
END $$;

-- Seed default keys without overwriting live values
INSERT INTO app_config (key, value, description) VALUES
  ('maintenance_mode', 'false'::jsonb, 'Uygulama bakımda mı? (true/false)'),
  ('welcome_message', '"AstroYorum''a Hoş Geldiniz!"'::jsonb, 'Karşılama mesajı')
ON CONFLICT (key) DO NOTHING;
