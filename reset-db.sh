#!/usr/bin/env bash
# Recria o banco do zero (DDL + DML). Use no Codespaces se quiser voltar aos dados de teste.
set -e
H=${DB_HOST:-db}; U=${DB_USER:-root}; P=${DB_PASSWORD:-lab123}
mysql -h"$H" -u"$U" -p"$P" -e "DROP DATABASE IF EXISTS sist_interno_lab"
mysql -h"$H" -u"$U" -p"$P" < src/main/resources/db/ddl.sql
mysql -h"$H" -u"$U" -p"$P" < src/main/resources/db/dml.sql
echo "Banco sist_interno_lab recriado."
