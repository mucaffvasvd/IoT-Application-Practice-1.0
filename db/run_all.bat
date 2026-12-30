@echo off
setlocal
rem AquaMES database bootstrap: execute 01 -> 08 in order.
rem Usage: run_all.bat [user] [password]   (default: root / 123456)
set "DIR=%~dp0"
set "MYSQL=D:\MySQL\server\bin\mysql.exe"
if not exist "%MYSQL%" set "MYSQL=mysql"
set "DB_USER=root"
set "DB_PASS=123456"
if not "%~1"=="" set "DB_USER=%~1"
if not "%~2"=="" set "DB_PASS=%~2"
set "MYSQL_PWD=%DB_PASS%"
for %%f in (01_schema_sys.sql 02_schema_base.sql 03_schema_inv_prc.sql 04_schema_prod.sql 05_schema_qms_eqm_col.sql 06_view.sql 07_trigger.sql 08_init_data.sql) do (
  echo [AquaMES] executing %%f ...
  "%MYSQL%" -u %DB_USER% --default-character-set=utf8mb4 aquames < "%DIR%%%f"
  if errorlevel 1 (
    echo [AquaMES] FAILED at %%f
    exit /b 1
  )
)
echo [AquaMES] Done: all 8 scripts executed successfully.
exit /b 0
