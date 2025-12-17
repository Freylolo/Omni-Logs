#!/bin/bash
set -e

echo "Creando bases de datos..."

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
  CREATE DATABASE omapi_db;
  CREATE DATABASE has;
  CREATE DATABASE age;
EOSQL

echo "Bases de datos creadas correctamente."
