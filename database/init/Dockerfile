FROM mcr.microsoft.com/mssql/server:2022-latest

COPY init.sh schema.sql seed.sql create-users.sql /db/

ENTRYPOINT ["/bin/bash", "/db/init.sh"]