@echo off
echo Starting AI Blockchain System...

REM Set environment variables
set SPRING_PROFILES_ACTIVE=dev
set CONTRACT_ADDRESS=0x123...
set CONTRACT_OWNER_ADDRESS=0x456...

echo Environment:
echo SPRING_PROFILES_ACTIVE=%SPRING_PROFILES_ACTIVE%
echo CONTRACT_ADDRESS=%CONTRACT_ADDRESS%
echo CONTRACT_OWNER_ADDRESS=%CONTRACT_OWNER_ADDRESS%

echo.
echo Building and starting the application...
call mvn clean spring-boot:run -Dspring-boot.run.main-class=com.embc.aiblockchain.SystemLauncher

REM Keep the window open if there's an error
if %ERRORLEVEL% NEQ 0 pause
