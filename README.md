# Proyecto de Aplicaciones Web (PAW)

## Group by sharing

_TODO: Descripción útil del proyecto_

### Dependencias

- `maven`: **any**
- `java`: **21**

### Setup del entorno

- **Unix:**
  - Correr los comandos `./tc i` para instalar e iniciar el servidor de **tomcat 9.0.87**.
  - Correr `./tc s` y `./tc p` para iniciar y parar el servidor de tomcat respectivamente.
  - Correr `./tc d` para empaquetar el proyecto y redeployarlo sobre el servidor en tomcat.
  - Si se usa un **IDE** como **IntelliJ IDEA**, simplemente generar el _run configuration_ para tomcat en versión local y como path indicar la ubicación de tomcat que es `$HOME/.local/share/tomcat/apache-tomcat-9.0.87/` por default.
- **Windows:**
  - Con correr `tc.bat` se descarga tomcat en `%APPDATA%\Tomcat`. Buscar y setear la variable indicada.
  - Por ahora para correr, redeployar y todo, usar un **IDE** como **IntelliJ IDEA**.
