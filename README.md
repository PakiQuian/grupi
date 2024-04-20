# Group by sharing - Proyecto de Aplicaciones Web (PAW)

_TODO: Descripción útil del proyecto_

## Dependencias

- `maven`: **any**
- `java`: **21**
- `git-flow`: en Windows ya viene instalado. En Ubuntu se instala con `apt`

## Setup del entorno

- **Unix:**
  - Correr los comandos `./tc i` para instalar e iniciar el servidor de **tomcat 9.0.87**.
  - Correr `./tc s` y `./tc p` para iniciar y parar el servidor de tomcat respectivamente.
  - Correr `./tc d` para empaquetar el proyecto y redeployarlo sobre el servidor en tomcat.
  - Si se usa un **IDE** como **IntelliJ IDEA**, simplemente generar el _run configuration_ para tomcat en versión local y como path indicar la ubicación de tomcat que es `$HOME/.local/share/tomcat/apache-tomcat-9.0.87/` por default.
- **Windows:**
  - Con correr `tc.bat` se descarga tomcat en `%APPDATA%\Tomcat`. Buscar y setear la variable indicada.
  - Por ahora para correr, redeployar y todo, usar un **IDE** como **IntelliJ IDEA**.

## Git flow

`gitflow` se basa en la creación de ramas promoviendo una separación entre **desarrollo** (_develop_) y **lanzamientos** (_releases_), utilizando ramificaciones de _features_ cortos que se mergean a la rama de desarrollo.

Para simplificar el manejo de dichas ramas, dicho plugin para git crea comandos que resumen una serie de pasos para asegurarse la mejor implementación de dicho modelado.

### Inicializando un gitflow repo

Para inicializar el modelado de gitflow en el repositorio actual debemos correr alguno de los siguientes comandos:

```bash
$ git flow init
$ git flow init -d  # toma los valores por default
```

> **Nota:** Para este trabajo, preferentemente corran `git flow init` sin el flag de defaults para que al momento de
> elegir el prefijo de las versiones elijan `v`.

### Manejando ramas

Ahora para el manejo de todas las ramas y del repo en general, transcribo del [README de gitflow](https://github.com/nvie/gitflow/blob/develop/README.mdown), el manual de como manejar las ramas.

Más abajo les dejo un [resumen](#resumiendo) de los comandos más usados.

- To list/start/finish feature branches, use:

  ```bash
  git flow feature
  git flow feature start <name> [<base>]
  git flow feature finish <name>
  ```

  For feature branches, the `<base>` arg must be a commit on `develop`.

- To push/pull a feature branch to the remote repository, use:

  ```bash
  git flow feature publish <name>
  git flow feature pull <remote> <name>
  ```

- To list/start/finish release branches, use:

  ```bash
  git flow release
  git flow release start <release> [<base>]
  git flow release finish <release>
  ```

  For release branches, the `<base>` arg must be a commit on `develop`.

- To list/start/finish hotfix branches, use:

  ```bash
  git flow hotfix
  git flow hotfix start <release> [<base>]
  git flow hotfix finish <release>
  ```

  For hotfix branches, the `<base>` arg must be a commit on `master`.

- To list/start support branches, use:
  ```bash
  git flow support
  git flow support start <release> <base>
  ```
  For support branches, the `<base>` arg must be a commit on `master`.

### Resumiendo

Les resumo entonces el flujo para trabajar en este tp:

1. Inicializar el gitflow en el repo local con `git flow init` (apretar `<enter>` en todos los prompts para aceptar el default hasta que pregunte por el prefijo de las versiones e ingresar `v`).
2. Crear una rama de feature con `git flow feature start <name>`.
3. **Opcional:** Si en vez de crear una feature continuamos con una existente, hacer `git flow feature track <name>`.
4. Hacer los cambios necesarios, testearlos y commitearlos 
5. **Opcional:** Si lo quieren pushear para que lo continúe otro hacen `git flow feature publish <name>`.
6. Terminar la rama de feature con `git flow feature finish <name>`.
7. Pushear la rama `develop` con `git push origin develop`.
8. Volver al paso 2.

Una vez que tengamos todos los features y haya que hacer el release al final del sprint vamos a hacer:

1. Crear una rama de release con `git flow release start <release>` (donde `<release>` es el número de la versión).
2. Hacer los cambios necesarios (cambiar credenciales de la BD, migraciones, etc.) y commitearlos.
3. Terminar la rama de release con `git flow release finish <release>`.
4. Pushear la rama `master` con `git push origin master`.
5. Pushear la rama `develop` con `git push origin develop`.
6. Pushear el tag de la versión con `git push origin v<release>` (donde `<release>` es el número de la versión).

Y listo, con eso ya tenemos el release hecho.
