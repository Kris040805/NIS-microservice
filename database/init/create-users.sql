IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'sites_app')
    CREATE LOGIN sites_app WITH PASSWORD = '$(SITES_DB_PASSWORD)';
ELSE
    ALTER LOGIN sites_app WITH PASSWORD = '$(SITES_DB_PASSWORD)';

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'sites_app')
   CREATE USER sites_app FOR LOGIN sites_app WITH DEFAULT_SCHEMA = sites_schema;

GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::sites_schema TO sites_app;
GO


IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'equipment_app')
    CREATE LOGIN equipment_app WITH PASSWORD = '$(EQUIPMENT_DB_PASSWORD)';
ELSE
    ALTER LOGIN equipment_app WITH PASSWORD = '$(EQUIPMENT_DB_PASSWORD)';

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'equipment_app')
   CREATE USER equipment_app FOR LOGIN equipment_app WITH DEFAULT_SCHEMA = equipment_schema;

GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::equipment_schema TO equipment_app;
GO


IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'gateway_app')
    CREATE LOGIN gateway_app WITH PASSWORD = '$(GATEWAY_DB_PASSWORD)';
ELSE
    ALTER LOGIN gateway_app WITH PASSWORD = '$(GATEWAY_DB_PASSWORD)';

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'gateway_app')
   CREATE USER gateway_app FOR LOGIN gateway_app WITH DEFAULT_SCHEMA = gateway_schema;

GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::gateway_schema TO gateway_app;
GO