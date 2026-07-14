@echo off
setlocal

REM Get the directory of this script
set "SCRIPT_DIR=%~dp0"
set "SCRIPT_DIR=%SCRIPT_DIR:~0,-1%"

REM Read SQL path safely from ../sqlPath
for /f "usebackq delims=" %%A in ("%SCRIPT_DIR%\..\sqlPath") do set "SQL_SUBPATH=%%A"

REM Build full path to clear.sql
set "SQL_FILE=%SCRIPT_DIR%\%SQL_SUBPATH%\clear.sql"

REM ---- CONFIG ----
REM Docker container name (adjust if needed)
set "PG_CONTAINER=examtrack-postgres-1"
set "PG_USER=examtrack"
set "PG_DB=examtrack"
REM ----------------

REM Debug info
echo SQL file: %SQL_FILE%
echo Using container: %PG_CONTAINER%
echo.

REM Run SQL inside the Docker container
docker exec -i %PG_CONTAINER% psql ^
  -U %PG_USER% ^
  -d %PG_DB% ^
  -f /dev/stdin < "%SQL_FILE%"

echo.
pause
endlocal
