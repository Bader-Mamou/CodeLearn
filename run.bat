@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo.
    echo JDK introuvable. Installez JDK 21 ou superieur et ajoutez-le au PATH.
    echo.
    pause
    exit /b 1
)

if exist "mvnw.cmd" (
    call mvnw.cmd javafx:run
) else (
    where mvn >nul 2>nul
    if errorlevel 1 (
        echo.
        echo Maven introuvable. Installez Maven 3.9+ ou utilisez le wrapper mvnw.cmd.
        echo.
        pause
        exit /b 1
    )
    call mvn javafx:run
)

if errorlevel 1 (
    echo.
    echo L'application s'est arretee avec une erreur.
    echo.
    pause
)
endlocal
