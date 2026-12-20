@echo off
setlocal

echo ========================================
echo   LightweightHologram - Spigot 1.8.8
echo   Building JAR...
echo ========================================

set SRC_DIR=src\main\java
set RES_DIR=src\main\resources
set LIB_DIR=libs
set OUT_DIR=out
set JAR_NAME=LightweightHologram-1.0.0.jar

if not exist %LIB_DIR%\spigot.jar (
    echo ERROR: spigot.jar nahi mila %LIB_DIR% folder mein!
    echo Apni server ki spigot.jar file libs/ folder mein rakhein.
    pause
    exit /b 1
)

if not exist %OUT_DIR% mkdir %OUT_DIR%

echo [1/3] Compiling Java sources (Target: Java 8)...
javac --release 8 -cp "%LIB_DIR%\spigot.jar" -d "%OUT_DIR%" %SRC_DIR%\com\yahya\hologram\*.java

if errorlevel 1 (
    echo Compilation fail hua!
    pause
    exit /b 1
)

echo [2/3: Copying resources...]
copy /Y "%RES_DIR%\plugin.yml" "%OUT_DIR%\"
copy /Y "%RES_DIR%\config.yml" "%OUT_DIR%\"

echo [3/3] Creating JAR...
cd /d "%OUT_DIR%"
:: Create a proper manifest
echo Manifest-Version: 1.0> MANIFEST.MF
echo Main-Class: com.yahya.hologram.LightweightHologramPlugin>> MANIFEST.MF
echo Created-By: BuildScript>> MANIFEST.MF
echo.>> MANIFEST.MF

jar cfm "%JAR_NAME%" MANIFEST.MF com plugin.yml config.yml

if errorlevel 1 (
    echo.
    echo ERROR: JAR creation fail hua!
    pause
    exit /b 1
)

echo.
echo ========================================
echo   SAFAL: %JAR_NAME% ban gaya hai!
echo   Path: %OUT_DIR%\%JAR_NAME%
echo ========================================
pause
