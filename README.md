# AstroEventos Android

Aplicación móvil para Android que permite visualizar eventos astronómicos como puestas y salidas de sol, fases lunares, eclipses y más.

## Descripción
Esta aplicación muestra eventos astronómicos basados en la ubicación GPS del usuario, permitiendo filtrar por vista diaria, semanal o mensual.

## Características
- **Eventos astronómicos**: Salidas/puestas de sol, fases lunares, eclipses, lluvias de meteoros
- **Información detallada**: Cada evento muestra título, fecha, hora y ubicación
- **Localización GPS**: Obtiene automáticamente la ubicación del usuario
- **Filtros de tiempo**: Vista diaria, semanal y mensual de eventos
- **Diseño Material**: Interfaz moderna siguiendo las guías de Material Design

## Requisitos
- Android 8.0 (API 26) o superior
- Permiso de ubicación GPS
- Conexión a internet (opcional para geocodificación)

## Tecnologías
- **Lenguaje**: Kotlin
- **Arquitectura**: MVVM (Model-View-ViewModel)
- **Componentes**:
  - Android Location Services (GPS)
  - RecyclerView con ListAdapter
  - LiveData y ViewModel
  - Corrutinas para operaciones asíncronas
  - Material Design Components

## Estructura del Proyecto
```
app/src/main/
├── java/com/astroeventos/
│   ├── data/
│   │   ├── EventRepository.kt    # Lógica de generación de eventos
│   │   └── LocationManager.kt    # Gestión de ubicación GPS
│   ├── model/
│   │   └── AstroEvent.kt         # Modelos de datos
│   └── ui/
│       ├── MainActivity.kt       # Activity principal
│       ├── MainViewModel.kt      # ViewModel
│       └── EventAdapter.kt       # Adaptador para RecyclerView
└── res/
    ├── layout/                   # Diseños XML
    ├── values/                   # Colores, strings, temas
    ├── drawable/                 # Iconos y fondos
    └── menu/                     # Menús
```

## Tipos de Eventos
- 🌅 Salida del Sol
- 🌇 Puesta del Sol  
- 🌙 Fases de la Luna (Nueva, Creciente, Llena, Menguante)
- 🌑 Eclipse Solar
- 🌕 Eclipse Lunar
- ☄️ Lluvia de Meteoros
- ⭐ Conjunciones Planetarias
- 🌍 Equinoccios y Solsticios

## Instalación
1. Clona este repositorio
2. Abre el proyecto en Android Studio
3. Sincroniza las dependencias de Gradle
4. Ejecuta en un dispositivo o emulador Android

## Permisos
La aplicación solicita los siguientes permisos:
- `ACCESS_FINE_LOCATION`: Para obtener la ubicación GPS precisa
- `ACCESS_COARSE_LOCATION`: Para ubicación aproximada
- `INTERNET`: Para posibles actualizaciones de datos

## Licencia
Proyecto educativo para demostración de uso de GIT y desarrollo Android.
