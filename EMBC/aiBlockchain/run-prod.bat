@echo off
REM Script to run the application in production mode

echo Setting up environment variables for production...
set SPRING_PROFILES_ACTIVE=prod
set CONTRACT_ADDRESS=0x123...
set CONTRACT_OWNER_ADDRESS=0x456...

echo Environment variables set:
echo SPRING_PROFILES_ACTIVE=%SPRING_PROFILES_ACTIVE%
echo CONTRACT_ADDRESS=%CONTRACT_ADDRESS%
echo CONTRACT_OWNER_ADDRESS=%CONTRACT_OWNER_ADDRESS%

echo Building and starting the application...
call mvn clean spring-boot:run

REM Keep the window open if there's an error
if %ERRORLEVEL% NEQ 0 pause
