# AstroEventos Android

Aplicación móvil para Android que permite manejar y visualizar eventos astronómicos.

## Descripción
Esta aplicación muestra información detallada sobre eventos astronómicos como:
- Puestas y salidas de sol urbanas
- Eclipses solares y lunares
- Fases de la Luna
- Otros eventos celestes visibles

Cada evento incluye:
- Título descriptivo
- Fecha de ocurrencia
- Lugar de visibilidad
- Hora exacta del evento

## Características
- **Localización GPS**: Detección automática de la ubicación del usuario para mostrar eventos visibles desde su posición
- **Filtros de tiempo**: 
  - Eventos diarios
  - Eventos semanales
  - Eventos mensuales
- **Interfaz intuitiva**: Diseño moderno y fácil de usar

## Requisitos
- Android 8.0 o superior
- Permiso de ubicación (GPS) activado
- Conexión a internet para sincronización de datos astronómicos

## Instalación
1. Clonar este repositorio
2. Abrir el proyecto en Android Studio
3. Compilar y ejecutar en un dispositivo o emulador Android

## Estructura del Proyecto
```
app/
├── src/
│   ├── main/
│   │   ├── java/          # Código fuente Java/Kotlin
│   │   ├── res/           # Recursos (layouts, strings, drawables)
│   │   └── AndroidManifest.xml
│   └── test/              # Tests unitarios
├── build.gradle
└── README.md
```

## Tecnologías Utilizadas
- **Lenguaje**: Kotlin/Java
- **API de ubicación**: Android Location Services
- **Cálculos astronómicos**: Librería especializada en efemérides
- **UI**: Material Design

## Licencia
Este proyecto es de uso educativo.
