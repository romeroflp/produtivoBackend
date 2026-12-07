ALTER TABLE reset_token
ADD COLUMN hash_confirmation_code VARCHAR(100),
ADD COLUMN is_verified BOOLEAN,
DROP COLUMN is_used;
