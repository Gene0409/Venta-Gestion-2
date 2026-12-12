@echo off
setlocal
cd /d "%~dp0"

echo ============================================
echo   Venta Gestion - Backend local
echo ============================================

echo Iniciando MySQL con Docker Compose...
docker compose up -d mysql
if errorlevel 1 (
  echo ERROR: No se pudo iniciar Docker Compose. Abre Docker Desktop y vuelve a intentar.
  pause
  exit /b 1
)

echo Esperando a que MySQL este disponible...
for /L %%i in (1,1,40) do (
  docker compose exec -T mysql mysqladmin ping -h 127.0.0.1 -uroot -pventa_local_2026 --silent >nul 2>&1
  if not errorlevel 1 goto mysql_ready
  timeout /t 2 /nobreak >nul
)

echo ERROR: MySQL no respondio dentro del tiempo esperado. Revisa: docker compose logs mysql
pause
exit /b 1

:mysql_ready
echo MySQL esta listo. Iniciando Spring Boot en http://localhost:8080
set SPRING_PROFILES_ACTIVE=local
call mvnw.cmd spring-boot:run
if errorlevel 1 (
  echo ERROR: Spring Boot no pudo iniciar. Revisa las variables de conexion y los mensajes anteriores.
)
pause
