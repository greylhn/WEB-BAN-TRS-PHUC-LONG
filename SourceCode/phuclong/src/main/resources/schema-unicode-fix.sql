-- Fix Vietnamese font/encoding for users.full_name (convert varchar -> nvarchar)
IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'dbo' AND TABLE_NAME = 'users' AND COLUMN_NAME = 'full_name' AND DATA_TYPE = 'varchar') ALTER TABLE dbo.users ALTER COLUMN full_name NVARCHAR(150) NOT NULL;
