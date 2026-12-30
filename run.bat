@echo off
chcp 65001 >nul
setlocal
rem 开发启动脚本：固定使用 JDK 8 与 Maven 3.9，避免误用系统里的 JDK 25
set "JAVA_HOME=D:\dev\jdk8"
set "MAVEN_HOME=D:\dev\apache-maven-3.9.16"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
cd /d "%~dp0"
mvn spring-boot:run
endlocal