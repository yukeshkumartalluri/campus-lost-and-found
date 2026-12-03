@echo off
REM Compiles and runs Campus Lost & Found on Windows
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  pause
  exit /b 1
)
del sources.txt
java -cp "out;lib/*" lostfound.Main
