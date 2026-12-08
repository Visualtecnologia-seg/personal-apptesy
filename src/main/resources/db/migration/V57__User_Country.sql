-- País da conta (o app agora atende outros países; fora do Brasil a conta não tem CPF)
ALTER TABLE user_ ADD COLUMN IF NOT EXISTS country varchar(2) DEFAULT 'BR';
