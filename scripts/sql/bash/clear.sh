#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

SQL_PATH="$SCRIPT_DIR/$(cat $SCRIPT_DIR/../sqlPath)"

PGPASSWORD='examtrack' psql -U examtrack -h localhost -p 5432 -d examtrack -c "\i $SQL_PATH/clear.sql"

