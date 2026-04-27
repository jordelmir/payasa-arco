# 🎪 PAYASA ARCO — El Portal Sonoro Neón

[![License](https://img.shields.io/badge/License-Proprietary-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg)](https://kotlinlang.org)

**Payasa Arco** no es solo un reproductor de música; es una declaración de intenciones estética y técnica. Diseñado para ofrecer una experiencia inmersiva neón, combina la potencia de **Media3/ExoPlayer** con una interfaz de usuario cyberpunk construida enteramente en **Jetpack Compose**.

---

## 🚀 Características Maestro

- **🌀 Matrix Rain Engine**: Fondo dinámico inspirado en Matrix con simbología de circo y notas musicales.
- **📀 Vinyl Experience**: Animación de rotación de vinilo con extracción de colores dinámicos vía Palette API.
- **🎤 Karaoke Sync**: Soporte nativo para archivos `.lrc` con scroll inteligente y resaltado de línea activa.
- **🎚️ Pro Equalizer**: Motor de audio de 31 bandas con Bass Boost, Virtualizer y presets exclusivos "Payasa".
- **📊 Payasa Insights**: Analítica avanzada de tus hábitos de escucha con mapas de calor y estadísticas detalladas.
- **🤡 Modo Bestia**: Easter egg secreto que transforma la UI en un festín visual RGB (Toca 10 veces el icono).

---

## 🛠️ Arquitectura y Tecnologías

El proyecto sigue los principios de **Clean Architecture** con un enfoque híbrido **MVVM + MVI**:

- **Core**: Multi-módulo para máxima separación de intereses.
- **Media**: Media3 Session Service para reproducción infalible en segundo plano.
- **Database**: Room Persistence con migraciones automatizadas.
- **DI**: Hilt para una inyección de dependencias robusta.
- **Async**: Kotlin Coroutines & Flow (Unidirectional Data Flow).
- **UI**: 100% Jetpack Compose con Design Tokens personalizados.

---

## 📦 Instalación y Setup

1.  **Clonar el repositorio**:
    ```bash
    git clone https://github.com/jordelmir/payasa-arco.git
    ```
2.  **Configurar Secretos**:
    Renombra el archivo `.env.example` a `.env` y añade tus tokens de API (Last.fm, etc.).
3.  **Compilar**:
    Abre el proyecto en **Android Studio Ladybug** (o superior) y sincroniza con Gradle.

---

## 🔒 Seguridad y Privacidad

- Todos los tokens y llaves de API están protegidos mediante `.gitignore` y cifrado en tiempo de compilación.
- La aplicación respeta el **Scoped Storage** de Android para garantizar la privacidad de tus archivos de audio.
- Sin telemetría intrusiva. Tus datos de escucha se quedan en tu dispositivo (Payasa Insights local).

---

## 🎪 Contribución

Este es un proyecto de nivel **Obra Maestra**. Si deseas contribuir, asegúrate de mantener el estándar de calidad y la estética neón. Los Pull Requests deben pasar todos los tests de arquitectura.

---

*Desarrollado con pasión por el equipo de Advanced Agentic Coding.*
