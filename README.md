# 💧 Mi día

## Qué es

Mi día es una app para llevar el seguimiento de la alimentación, el agua, la
actividad, el sueño, el ciclo menstrual y las medidas corporales. Es una web
instalable (PWA) que también se puede empaquetar como APK para Android.
Es orientativa y no sustituye el consejo de profesionales de la salud.

- **Web:** https://alcallata.github.io/Salud-app/
- **Repositorio:** https://github.com/alcallata/Salud-app

## Datos y limitaciones

- Los datos se guardan en cada dispositivo; no hay sincronización.
- Para cambiar de móvil: Perfil > Exportar copia, y en el otro Importar copia
  (sustituye los datos actuales).
- Las alarmas no suenan con la app cerrada.
- Calorías, nutrientes, gramos y gasto son estimaciones.

## Cómo funciona

Arriba se elige la fecha del registro y se abren los ajustes.

- **Hoy:** resumen del día, barra de pasos, horas dormidas, agua y gasto
  estimado. La primera vez que se abre cada día pregunta cuánto has dormido.
- **Comidas:** cada horario es desplegable. Se marcan los alimentos (o se escriben
  en "Otros") y se ajustan los gramos; los valores se actualizan al momento.
  "Calcular gramos" propone cantidades y "Me lo como" guarda la comida.
  Permite añadir alimentos propios, ver ideas y crear, ordenar (manteniendo
  pulsado) o eliminar horarios.
- **Actividad:** entrenamientos por deporte y minutos, pasos y gasto estimado.
- **Calendario:** registros, medidas y gráficas. Verde: pasos, agua y sueño
  cumplidos; rojo: falta alguno; la gota marca la menstruación.
- **Objetivos:** objetivos nutricionales, pasos diarios y meta de peso.
- **Perfil:** datos personales, medidas, sueño recomendado, salud, medicación y
  copias de seguridad.
- **Ajustes:** agua y horas de aviso.

Primeros pasos: completa en Perfil la fecha de nacimiento, la altura y una
valoración con tu peso. Sin esos datos no se calculan las necesidades diarias.


## Usar desde GitHub

Solo usar la app: abre https://alcallata.github.io/Salud-app/

- Android (Chrome): menú ⋮ > Instalar aplicación / Añadir a pantalla de inicio.
- iPhone (Safari): Compartir > Añadir a pantalla de inicio.
- Ordenador (Chrome o Edge): icono de instalar en la barra de direcciones.

Descargar el código: en el repositorio pulsa Code > Download ZIP y descomprime.
Abrir index.html desde el disco no instala la app ni activa el modo sin
conexión; debe servirse por HTTPS.


## Descargar e instalar el APK (Android)

El APK con contador de pasos se genera en GitHub:

1. Actions > Crear APK > Run workflow. Necesita los secretos
     KEYSTORE_PASSWORD y KEYSTORE_BASE64. No subas la clave al repositorio.
2. Al terminar en verde, descarga mi-dia-apk y descomprímelo.
3. Opcional: adjunta el .apk en Releases para descargarlo desde
     https://github.com/alcallata/Salud-app/releases
4. En el móvil, abre el .apk y permite "Instalar apps desconocidas".
5. Concede actividad física y notificaciones. Los pasos se cuentan solos y
     aparece una notificación fija. En Batería, elige "Sin restricciones".

Los cambios publicados en la web llegan a la app al abrirla con internet. Solo
hace falta otro APK si cambia la carpeta android.

## Alimentos en internet

Si un alimento no se reconoce, la app lo busca en Open Food Facts (se envía el
nombre). Los datos son aproximados: revísalos.
