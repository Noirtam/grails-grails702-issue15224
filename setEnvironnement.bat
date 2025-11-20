@REM SET GRAILS_HOME=C:\Program_CG33\grails\grails-7.0.0-bin
SET GRAILS_HOME=C:\Program_CG33\grails\apache-grails-7.0.2-bin
echo %GRAILS_HOME%


@REM set JAVA_HOME=C:/Program_CG33/java/openjdk-jdk-11.0.2
set JAVA_HOME=C:/Program_CG33/java/jdk-11.0.21+9
set JAVA_HOME=C:/Program_CG33/java/jdk-17.0.9+8
SET PATH=%GRAILS_HOME%/bin;%JAVA_HOME%\bin;%PATH%

grails --version
pause
