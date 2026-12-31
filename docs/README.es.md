# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG es una aplicación root que prepara un dispositivo Samsung Galaxy para mediciones de módem. Al abrirla, envía la solicitud de permiso DIAG y comprueba la conexión con el módem (MPSS); una vez lista, permite lanzar Network Signal Guru (NSG) con **Abrir NSG**.

## Requisitos

- Un dispositivo Samsung Galaxy compatible con Android 17 (API 37) o superior (`minSdk = 37`, `targetSdk = 37`)
- Un entorno root funcional como KernelSU
- Network Signal Guru instalado por separado para las mediciones

En dispositivos no compatibles muestra un aviso; si no puede leer la versión de One UI, pulsa **Reintentar**. Las actualizaciones del sistema o del módem pueden afectar la compatibilidad incluso en el mismo modelo.

## Instalación y uso

1. Instala el APK firmado desde [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) o [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases).
2. **Concede acceso root a Galaxy DIAG** en KernelSU o en tu gestor root (si ocultas `su`, concede el permiso antes de abrirla por primera vez).
3. Abre Galaxy DIAG; preparar la conexión puede tardar más de diez segundos.
4. Cuando la tarjeta indique que está listo para medir, pulsa **Abrir NSG**.

Usa **Comprobar estado** para verificar la conexión y **Volver a aplicar** si aparece una conexión parcial.

## Aplicación automática al arrancar y revocación

**Aplicar al arrancar** viene activado por defecto: aplica el permiso DIAG una vez tras iniciar el dispositivo o actualizar la app (con hasta dos reintentos si falla). Si lo desactivas, se conserva la preferencia.

Selecciona **Revocar permiso DIAG → Revocar** para desactivar la aplicación automática y solicitar la desconexión. **Aunque Aplicar al arrancar esté desactivado, abrir Galaxy DIAG vuelve a aplicar el permiso DIAG** — deja la app cerrada hasta la siguiente medición para mantenerlo desactivado.

## Interfaz e idiomas compatibles

Utiliza Material 3 con temas predeterminado del sistema, claro y oscuro, compatibilidad con **Material You** y vista a pantalla completa de **Licencias de código abierto** con búsqueda y copia.

### Idiomas compatibles

La aplicación admite por completo los 10 idiomas siguientes. En Android 13 y posteriores, también puedes elegir el idioma de forma independiente en **Ajustes → Aplicaciones → Galaxy DIAG → Idioma**.

- Inglés (`en`)
- Japonés (`ja`)
- Coreano (`ko`)
- Chino simplificado (`zh-CN`)
- Chino tradicional (`zh-TW`)
- Ruso (`ru`)
- Portugués (Brasil) (`pt-BR`)
- Indonesio (`id`)
- Turco (`tr`)
- Español (`es`)

## Batería, privacidad y tamaño del APK

No ejecuta servicios persistentes, ni monitorización periódica ni peticiones de red propias; el proceso auxiliar root termina en cuanto finaliza la operación. El APK de lanzamiento utiliza R8, excluye metadatos innecesarios, incluye únicamente los 10 idiomas admitidos y cuenta con firma V2/V3.

## Licencia y documentación relacionada

Galaxy DIAG se distribuye bajo [MIT License](../LICENSE). Informa de problemas en [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues). No es una aplicación oficial de Samsung.

- [Guía de desarrollo (desarrollo, firma y validación)](DEVELOPMENT.md)
- [Análisis del comportamiento DIAG y comparación de firmware](qualcomm-diag-firmware-comparison.md)
- [Entorno de compilación](build-environment.md)

[Catálogo de aplicaciones OneUI Mods](https://github.com/OneUI-Mods)

## Apoya el desarrollo

Si este proyecto te resulta útil, puedes apoyar mi trabajo a través de [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoya el desarrollo](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
