@echo off
chcp 65001 >nul
rem 编译并运行全部 JUnit 5 单元测试（无需安装 Maven）
setlocal
if not exist out mkdir out
if not exist out\test mkdir out\test
if exist out\main-sources.txt del out\main-sources.txt
if exist out\test-sources.txt del out\test-sources.txt
for /r src\main\java %%f in (*.java) do echo %%f>> out\main-sources.txt
for /r src\test\java %%f in (*.java) do echo %%f>> out\test-sources.txt

javac -encoding UTF-8 -d out @out\main-sources.txt
if errorlevel 1 goto :fail

javac -encoding UTF-8 -d out\test -cp out;lib\junit-platform-console-standalone-1.10.2.jar @out\test-sources.txt
if errorlevel 1 goto :fail

java -jar lib\junit-platform-console-standalone-1.10.2.jar --class-path out;out\test --scan-class-path --details=summary
if errorlevel 1 goto :fail
echo.
echo All tests passed.
goto :eof

:fail
echo Build or tests failed.
exit /b 1
