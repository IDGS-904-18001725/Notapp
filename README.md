# Notapp - Aplicación de Notas con Patrón Strategy

Una aplicación Android moderna para tomar notas, implementada en Kotlin usando Jetpack Compose, Material3, MVVM, Hilt y el patrón Strategy.

## Características

- ✅ **CRUD completo**: Crear, leer, actualizar y eliminar notas
- ✅ **Patrón Strategy**: Dos estrategias de almacenamiento (Room y JSON)
- ✅ **Ordenamiento dinámico**: Por fecha de creación, título o última edición
- ✅ **UI moderna**: Jetpack Compose con Material3
- ✅ **Arquitectura MVVM**: Con ViewModels y StateFlow
- ✅ **Inyección de dependencias**: Hilt
- ✅ **Persistencia local**: Room Database y archivos JSON

## Tecnologías

- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose + Material3
- **Arquitectura**: MVVM
- **DI**: Hilt
- **Base de datos**: Room
- **Navegación**: Navigation Compose

## Estructura del Proyecto

```
com.example.notapp
├── data/
│   ├── local/room/        # Room entities, DAO, Database
│   ├── local/file/        # JSON file management
│   ├── strategy/storage/  # StorageStrategy implementations
│   ├── strategy/sorter/   # SortStrategy implementations
│   ├── repository/        # NotesRepository
│   └── di/                # Hilt modules
├── domain/
│   └── model/             # Note.kt
└── ui/
    ├── note_list/         # Lista de notas
    ├── note_edit/         # Edición/creación
    └── theme/             # Material3 theme
```

## Cómo compilar

1. **Abrir en Android Studio**: Importa el proyecto
2. **Sincronizar**: Gradle sync automático
3. **Ejecutar**: Run 'app' en dispositivo/emulador

## Uso de la Aplicación

1. **Crear nota**: Toca el botón "+" flotante
2. **Editar nota**: Toca cualquier nota de la lista
3. **Eliminar nota**: Toca el icono de basura en cada nota
4. **Cambiar ordenamiento**: Menú de opciones en la barra superior
5. **Cambiar almacenamiento**: Icono de almacenamiento (Room ↔ JSON)

## Patrón Strategy Implementado

### StorageStrategy
- `RoomStorageStrategy`: Almacena en base de datos Room
- `JsonFileStorageStrategy`: Almacena en archivo JSON local

### SortStrategy
- `SortByCreationDateStrategy`: Ordena por fecha de creación
- `SortByTitleStrategy`: Ordena alfabéticamente por título
- `SortByLastModifiedStrategy`: Ordena por última modificación

## Requisitos

- Android Studio Hedgehog o superior
- SDK mínimo: API 24 (Android 7.0)
- SDK objetivo: API 36
