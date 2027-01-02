MI DIA - PROYECTO ANDROID PARA GENERAR APK EN GITHUB
====================================================

Este proyecto empaqueta la app web actualizada como una app Android sin conexion.
Incluye el icono nuevo, selector de fotos/copias de seguridad y soporte para el
contador de pasos del telefono cuando la app esta abierta y el sensor existe.

QUE NECESITAS
-------------
- Una cuenta de GitHub y un repositorio donde puedas subir archivos.
- Un telefono Android para instalar el APK.
- Una clave privada de firma para generar versiones que actualicen una APK
  anterior sin desinstalarla. No subas nunca esa clave al repositorio.

SUBIR EL PROYECTO
-----------------
1. Descomprime la carpeta "Mi-dia-APK-GitHub".
2. Crea un repositorio nuevo en GitHub, por ejemplo "mi-dia-android".
3. Sube el CONTENIDO de esta carpeta a la raiz del repositorio. Deben quedar
   visibles README.txt, settings.gradle, app y .github/workflows/build-apk.yml.
   No subas unicamente el archivo ZIP.
4. En GitHub abre la pestaña Actions y habilita los flujos si GitHub lo solicita.
   El flujo se ejecuta al subir cambios y tambien puede iniciarse manualmente:
   Actions > Crear APK de Mi dia > Run workflow.

DESCARGAR E INSTALAR EL APK DE PRUEBA
-------------------------------------
1. Abre Actions y entra en la ejecucion que haya terminado correctamente.
2. En Artifacts, descarga "mi-dia-apk-debug".
3. Descomprime ese archivo y copia app-debug.apk al telefono.
4. Abre el APK en Android y, si el sistema lo solicita, permite temporalmente
   instalar aplicaciones desde la app que abriste (Archivos o el navegador).
5. Esta version de prueba tiene el identificador com.midia.salud.debug y puede
   instalarse junto a una version de distribucion.

FIRMAR EL APK DE DISTRIBUCION
-----------------------------
Para actualizar la misma app conservando sus datos, las versiones deben usar
el mismo identificador y la misma clave de firma. La clave se crea una sola vez
y se conserva para siempre; si se pierde, Android no permitira actualizar esa
instalacion con otra clave.

1. En un terminal que tenga Java/keytool (por ejemplo, el terminal de Android
   Studio) crea una clave. Cambia la ruta del archivo si lo deseas:

   keytool -genkeypair -v -keystore mi-dia-release.jks -alias mi-dia -keyalg RSA -keysize 2048 -validity 10000

   Guarda el archivo .jks y sus contrasenas en un lugar privado con copia de
   seguridad. No los incluyas en GitHub ni los envies por chat.

2. En GitHub, abre el repositorio y ve a Settings > Secrets and variables >
   Actions > New repository secret. Crea estos cuatro secretos:

   ANDROID_KEYSTORE_BASE64
   ANDROID_KEYSTORE_PASSWORD
   ANDROID_KEY_ALIAS
   ANDROID_KEY_PASSWORD

3. Para obtener el valor de ANDROID_KEYSTORE_BASE64 en Windows PowerShell,
   usa la ruta real de tu clave:

   $b64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\ruta\mi-dia-release.jks"))
   Set-Clipboard -Value $b64

   Pega el contenido del portapapeles en el secreto de GitHub. En los otros
   secretos introduce las contrasenas y el alias usados al crear la clave.

4. Ejecuta de nuevo el flujo en Actions. Cuando los cuatro secretos esten
   configurados, tambien aparecera el artefacto "mi-dia-apk-firmado". Descarga
   y extrae app-release.apk para instalar la version de distribucion.

ACTUALIZACIONES Y DATOS
-----------------------
- Antes de reemplazar una instalacion existente, exporta la copia JSON desde
  Perfil > Copias de seguridad y guardala en un lugar privado.
- Para actualizar sin borrar los datos, el APK nuevo debe conservar el mismo
  applicationId (com.midia.salud) y estar firmado con la misma clave que la
  app instalada. En cada version nueva aumenta versionCode en app/build.gradle.
- Si el APK que ya tienes usa otro identificador o fue firmado con otra clave,
  Android rechazara la actualizacion. En ese caso necesitarias el proyecto y
  la clave con los que se genero aquel APK; desinstalarlo puede borrar sus datos.
- El APK de prueba y el APK firmado tienen identificadores distintos. El de
  prueba no sustituye al firmado.
- El contador de pasos requiere permiso de actividad fisica y sensor compatible.
  La app lee el sensor mientras esta abierta; tambien se pueden anotar los pasos
  manualmente. Fotos y copias usan los selectores de archivos de Android.
- Este flujo genera archivos APK para descargar desde GitHub Actions. No publica
  la app en Google Play. No se genero un APK en este equipo: GitHub lo compilara
  al subir el proyecto y ejecutar el flujo.
