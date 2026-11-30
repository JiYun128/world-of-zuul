@echo off
chcp 65001 >nul
if not exist out mkdir out
if exist out\sources.txt del out\sources.txt
for /r src\main\java %%f in (*.java) do echo %%f>> out\sources.txt
javac -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 goto :eof
java -Dfile.encoding=UTF-8 -cp out zuul.Game
