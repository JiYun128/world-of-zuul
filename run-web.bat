@echo off
chcp 65001 >nul
rem 编译并启动网页版（默认端口 8080，会自动打开浏览器）
setlocal
if not exist out mkdir out
if exist out\main-sources.txt del out\main-sources.txt
for /r src\main\java %%f in (*.java) do echo %%f>> out\main-sources.txt
javac -encoding UTF-8 -d out @out\main-sources.txt
if errorlevel 1 goto :eof
java -Dfile.encoding=UTF-8 -cp out zuul.web.WebServer 8080
