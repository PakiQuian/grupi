# Proyecto de Aplicaciones Web (PAW)

En este repo voy a estar haciendo el seguimiento de las clases teóricas, en cuanto al respositorio que se arma en clase. Para que el proyecto del repo funcione se necesitan las siguientes dependencias:

- `maven`
- `java8`

El proyecto está configurado para funcionar con **java** versión 8. Si se utiliza algún IDE como Eclipse o IntelliJ, configurar bajo _Project settings..._ la versión mencionada de **java**.

Si se utiliza un editor de código como NeoVim o VSCode y utilizan `jdtls` como **LSP**, utilicen **java** versión 17 para arriba, porque con versiones previas el LSP no funciona. Y luego, para correr por terminal el comando, como quieren utilizar la versión 8, exportar la variable `JAVA_HOME` con el path al home de dicha versión.

```bash
# Por ejemplo
export JAVA_HOME=/usr/lib/jvm/java-8-openjdk
```

Luego, para correr el proyecto y hacer andar el servidor, simplemente ejecutar:

```bash
mvn tomcat7:run
```
