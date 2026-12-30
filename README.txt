MI DIA - GUIA DE USO E INSTALACION

QUE ES
Mi dia es una aplicacion web instalable (PWA) para llevar un seguimiento
personal de alimentacion, actividad, descanso, ciclo y medidas corporales.
Es una herramienta de orientacion y no sustituye el consejo de profesionales
de salud.

FUNCIONES PRINCIPALES
- Hoy: resumen del dia, seguimiento del agua y registro del descanso.
- Comidas: registro de platos y estimaciones de kcal, proteinas, hidratos,
  grasas y fibra. El calculador permite seleccionar fuentes de proteina,
  hidratos y grasas, anadir otros ingredientes por escrito y ajustar
  cantidades segun los objetivos.
- Actividad: seguimiento de pasos y entrenamientos.
- Calendario: consulta de registros y tendencias en distintos periodos.
- Objetivos: configuracion de metas personales y nutricionales.
- Perfil: datos de salud, medicacion y valoraciones de peso y medidas
  corporales, agrupadas por fecha y desplegables.

DESCARGAR DESDE GITHUB
1. En el repositorio de GitHub, pulsa Code > Download ZIP.
2. Descomprime el ZIP en el ordenador.
3. Para usar la version instalable, primero publica el contenido de la carpeta
   en GitHub Pages u otro alojamiento HTTPS. Abrir index.html directamente
   desde Archivos/Explorador (direccion file://) no instala la PWA y puede
   impedir que funcione el modo sin conexion.

PUBLICAR CON GITHUB PAGES
1. Sube el contenido de esta carpeta a la raiz del repositorio: index.html,
   manifest.webmanifest, sw.js, los iconos y este README.txt. No subas el ZIP
   como unico archivo ni anides esta carpeta dentro de otra.
2. En GitHub, abre Settings > Pages.
3. En Build and deployment, selecciona Deploy from a branch, la rama main y
   la carpeta /(root). Guarda los cambios.
4. Cuando termine la publicacion, GitHub mostrara una direccion HTTPS similar
   a https://TU-USUARIO.github.io/NOMBRE-DEL-REPOSITORIO/
5. Si usas GitHub Pages gratuito, normalmente el repositorio debe ser publico.

INSTALAR EN UN ORDENADOR (WINDOWS O MAC)
1. Abre la direccion HTTPS publicada en Google Chrome o Microsoft Edge.
2. En Chrome, usa el icono Instalar de la barra de direcciones o el menu >
   Instalar Mi dia. En Edge, abre el menu > Aplicaciones > Instalar este sitio
   como una aplicacion. El texto exacto puede variar segun la version.
3. Abre Mi dia desde el acceso directo o desde la lista de aplicaciones.
   Tambien puedes usarla en el navegador sin instalarla.

INSTALAR EN ANDROID
1. Abre la direccion HTTPS en Chrome.
2. Abre el menu y selecciona Instalar aplicacion o Anadir a pantalla de inicio.
3. Confirma y abre Mi dia desde el nuevo icono.

INSTALAR EN IPHONE
1. Abre la direccion HTTPS en Safari; no abras el HTML desde la app Archivos.
2. Pulsa Compartir > Anadir a pantalla de inicio > Anadir.
3. Abre Mi dia desde el nuevo icono.

La primera visita requiere conexion a internet para cargar y preparar la app.
Despues puede abrirse sin conexion. Si se publica una actualizacion, abre la
direccion HTTPS con conexion y vuelve a cargar la pagina para recibirla.

DATOS, PRIVACIDAD Y LIMITACIONES
La app no tiene servidor ni sincronizacion: los datos se guardan en el
navegador de cada dispositivo y no pasan automaticamente del ordenador al
movil. En Perfil puedes exportar e importar una copia para transferir datos.
No subas archivos de copia de seguridad JSON al repositorio: pueden contener
informacion personal y de salud.

Si el repositorio es publico, cualquiera podra ver el codigo y abrir la app
publicada; esto no publica los datos guardados localmente en tu dispositivo.
Las cifras nutricionales y de salud son estimaciones, no consejo medico.
Las alarmas programadas con la pagina cerrada no estan disponibles en esta
version web.
