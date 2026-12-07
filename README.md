# Servicio Técnico · Reportes digitales

App Android nativa para registrar mantenimientos preventivos y correctivos de equipos de cómputo sin papel: captura de datos en el teléfono, firmas del cliente y del técnico, evidencias fotográficas y generación de un PDF con los formatos oficiales llenos.

Funciona 100% offline.

## Stack

- Kotlin + Jetpack Compose + Material 3
- MVVM (ViewModel + StateFlow), Hilt
- Room y DataStore
- PdfBox-Android para generar el PDF sobre la plantilla
- CameraX / Photo Picker para fotos y firmas

## Estado del proyecto

- [x] **Fase 1 · Motor de generación del PDF**
- [ ] Fase 2 · Base del proyecto (navegación, Room, Ajustes)
- [ ] Fase 3 · Captura de datos por pasos
- [ ] Fase 4 · Firmas (dibujo e imagen)
- [ ] Fase 5 · Evidencias fotográficas
- [ ] Fase 6 · Cierre y validación
- [ ] Fase 7 · PDF completo
- [ ] Fase 8 · Pulido y pruebas en campo

## Archivos que no están en el repositorio

**Plantilla del PDF.** La app escribe sobre un PDF de plantilla ubicado en `app/src/main/assets/plantilla_formatos.pdf`. Ese archivo no está incluido porque es un formato privado de terceros. Para compilar y probar, coloca tu propia plantilla con ese nombre, o usa `blanco.pdf` para generar sobre páginas en blanco.

**Imágenes de prueba.** Los datos de prueba usan una firma y una foto ubicadas en `app/src/main/assets/pruebas/` (`firma_prueba.png` en PNG con fondo transparente y `foto1.jpg`). Coloca las tuyas con esos nombres.

## Privacidad

Las capturas y demos de este repositorio usan datos ficticios.
