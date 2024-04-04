@echo off

curl -o apache-tomcat-9.0.87.zip https://dlcdn.apache.org/tomcat/tomcat-9/v9.0.87/bin/apache-tomcat-9.0.87-windows-x64.zip
tar -xf apache-tomcat-9.0.87.zip
md %APPDATA%\Tomcat
move apache-tomcat-9.0.87 %APPDATA%\Tomcat
del apache-tomcat-9.0.87.zip

echo Tomcat has been installed successfully
echo Add the following variables to your environment variables:
echo CATALINA_HOME=%APPDATA%\Tomcat\apache-tomcat-9.0.87

CATALINA_HOME\bin\startup.bat
