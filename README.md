# Calista – Mobile Virtual Assistant

Calista is a mobile virtual assistant designed to centralize productivity, organization, and automation features into a single intelligent application. The project combines artificial intelligence, voice interaction, scheduling tools, note management, and financial tracking to support daily personal and professional activities.

The application was built with a strong focus on modularity, scalability, and maintainability, allowing continuous evolution and integration of new features over time.

---

## Table of Contents

- Overview  
- Motivation  
- Key Features  
- Architecture Overview  
- Technologies and Stack  
- Project Structure  
- Setup and Installation  
- Running the Application  
- Development Guidelines  
- Version Control Strategy  
- Roadmap  
- License  
- Author  
- Contributions  

---

## Overview

Calista aims to act as a personal digital assistant capable of understanding user input through text and voice, organizing information efficiently, and executing common productivity-related tasks.

Instead of relying on multiple disconnected applications for notes, scheduling, and basic financial control, Calista offers a unified experience driven by an assistant-oriented interface.

The project is suitable both as a functional application and as a foundation for experimentation with AI-driven mobile systems.

---

## Motivation

The motivation behind Calista is to explore how modern mobile technologies can be combined with artificial intelligence to simplify everyday workflows. The project focuses on:

- Reducing friction between user intent and task execution  
- Centralizing common productivity tools  
- Experimenting with conversational and voice-driven interfaces  
- Providing a scalable architecture for future expansion  

---

## Key Features

- Conversational AI-based chat interface  
- Voice command interaction  
- Personal agenda and event scheduling  
- Notes management with multimedia support  
- Basic personal finance tracking  
- Modular and extensible architecture  
- Clean separation between core logic and UI components  

---

## Architecture Overview

Calista follows a modular architecture where each major feature is isolated into its own logical layer. This approach improves maintainability and allows independent evolution of features.

High-level architectural principles include:

- Clear separation of concerns  
- Reusable components  
- Minimal coupling between modules  
- Gradle-based dependency management  

The architecture supports future integrations such as external APIs, cloud services, or additional AI models.

---

## Technologies and Stack

### Mobile Application
- Kotlin
- Android SDK
- Android Jetpack components
- Gradle (Kotlin DSL)

### JavaScript / Node Components
- Node.js
- npm

### Development Tools
- Android Studio
- Git
- GitHub

---

## Project Structure

```text
Calista/
├── app/                    # Android application source code
│   ├── src/
│   └── build.gradle.kts
├── gradle/                 # Gradle wrapper and configuration
├── build.gradle.kts        # Root Gradle configuration
├── settings.gradle.kts     # Gradle settings
├── gradlew                 # Gradle wrapper (Unix)
├── gradlew.bat             # Gradle wrapper (Windows)
├── package.json            # Node.js dependencies and scripts
├── package-lock.json       # Dependency lock file
├── .gitignore              # Git ignore rules
└── LICENSE                 # Project license
