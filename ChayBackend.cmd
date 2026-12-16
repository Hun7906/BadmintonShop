@echo off
cd /d "%~dp0backend" || exit /b 1
where node >nul 2>&1 || (echo Cai Node.js 22 LTS roi mo lai file nay. & pause & exit /b 1)
if not exist .env (
 node -e "const fs=require('fs');fs.writeFileSync('.env',fs.readFileSync('.env.example','utf8').replace('change-this-to-a-long-random-string',require('crypto').randomBytes(32).toString('hex')).replace('HOST=0.0.0.0','HOST=127.0.0.1'))"
 if errorlevel 1 goto fail
)
if not exist .setup-ok (
 call npm run setup
 if errorlevel 1 goto fail
 echo OK>.setup-ok
)
call npm start
:fail
pause
