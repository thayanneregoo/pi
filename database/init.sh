#!/bin/bash
# Cria o banco e executa os scripts em ordem. -b aborta no primeiro erro.
SQLCMD="/opt/mssql-tools18/bin/sqlcmd -S sqlserver -U sa -P $MSSQL_SA_PASSWORD -C -b"
$SQLCMD -Q "IF DB_ID(N'delivery_facil') IS NULL CREATE DATABASE [delivery_facil]" || exit 1
for f in /scripts/01_modelo_fisico.sql /scripts/02_rotinas.sql /scripts/03_carga_inicial.sql; do
  echo "Executando $f"
  $SQLCMD -d delivery_facil -i "$f" || exit 1
done
echo "Banco inicializado."
