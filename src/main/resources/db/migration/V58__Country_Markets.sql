-- Cada país tem o seu OPUS: a viagem guarda para qual país o profissional vai,
-- e o profissional escolhe se atende por vídeo clientes de outros países.
ALTER TABLE professional_trip_ ADD COLUMN IF NOT EXISTS country varchar(2);
ALTER TABLE professional_trip_ ADD COLUMN IF NOT EXISTS hourly_rate numeric(12,2);
ALTER TABLE professional_area_ ADD COLUMN IF NOT EXISTS online_abroad boolean DEFAULT false;
CREATE INDEX IF NOT EXISTS idx_user_country ON user_ (country);
CREATE INDEX IF NOT EXISTS idx_trip_country ON professional_trip_ (country, start_date, end_date);
