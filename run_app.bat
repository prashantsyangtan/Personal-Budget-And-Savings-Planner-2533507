@echo off
REM Budget Tracker GUI - Application Launcher
REM This batch file runs the Budget Tracker application with proper Java and JavaFX configuration

echo Starting Budget Tracker GUI...
echo.

REM Set paths
set JAVA_HOME=C:\Program Files\Java\jdk-25
set JAVAFX_SDK=C:\javafx-sdk-26
set MYSQL_JAR=D:\PCPS\ST\mysql-connector-j-9.6.0\mysql-connector-j-9.6.0.jar
set APP_HOME=%~dp0

REM Run the application
"%JAVA_HOME%\bin\java" ^
  --module-path "%JAVAFX_SDK%\lib" ^
  --add-modules javafx.controls,javafx.fxml ^
  -cp "%APP_HOME%\bin;%JAVAFX_SDK%\lib\*;%MYSQL_JAR%" ^
  application.BudgetTrackerGUI

echo.
echo Application closed.
pause
