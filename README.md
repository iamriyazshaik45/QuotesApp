<img width="1080" height="2340" alt="image" src="https://github.com/user-attachments/assets/f2e3a87e-aee3-4d8b-b5e7-413f54f3ca2e" /># QuotesApp 📱

A native Android application built using **Kotlin**, following the MVVM architectural pattern and modern Android development practices.

QuotesApp allows users to explore inspirational quotes and manage their favorite quotes with a clean, intuitive user interface.

## 🚀 Features

- Fetch quotes from a remote REST API.
- Display quotes in a user-friendly interface.
- Save and manage favorite quotes using Room Database.
- Support asynchronous operations using Kotlin Coroutines.
- Reactive UI updates using StateFlow.
- Modern Material 3 UI components.
- XML layouts with ViewBinding.
- Dependency management using Hilt.
- Structured codebase following MVVM architecture.

## 📸 Screenshots

### Quotes Screen

Browse inspirational quotes, search by quote or author, and quickly save or mark quotes as favorites.

<img width="1080" height="2340" alt="image" src="https://github.com/user-attachments/assets/09802c04-d1e6-402f-8fd7-331c1b7277ae" />


### Quote Details Screen

View individual quotes, save them for later, mark them as favorites, and share them with others.

<img width="1080" height="2340" alt="image" src="https://github.com/user-attachments/assets/67a04bcc-d341-4c7e-8723-500b74213d70" />


## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| XML | UI development |
| ViewBinding | View interaction |
| Material 3 | UI components and design |
| MVVM | Application architecture |
| Retrofit | Network communication |
| Room Database | Local data persistence |
| Hilt | Dependency injection |
| Kotlin Coroutines | Asynchronous programming |
| StateFlow | Reactive state management |
| Gradle | Build automation |

## 🏗️ Architecture

The application follows the **Model-View-ViewModel (MVVM)** architectural pattern to separate UI, business logic, and data responsibilities.

The architecture consists of:

- **View:** Activities and Fragments responsible for displaying UI.
- **ViewModel:** Manages UI-related state and business logic.
- **Repository:** Acts as a single source of access to data sources.
- **Data Sources:** Retrofit for remote API communication and Room for local data persistence.

## 🌐 API Integration

QuotesApp uses the DummyJSON Quotes API to retrieve quote data.

**API Endpoint:**

https://dummyjson.com/quotes

Retrofit is used for network requests and handling API responses.

## 💾 Local Database

Room Database is used for local data persistence.

It provides structured local storage and allows the application to manage saved quote data.

## 💉 Dependency Injection

Hilt is used for dependency injection to manage dependencies and improve modularity and testability.

## 📂 Project Structure

```text
QuotesApp/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/riyazproject/quotesapp/
│           │       ├── data/
│           │       ├── di/
│           │       ├── ui/
│           │       ├── viewmodel/
│           │       └── ...
│           │
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

*Note: Directory names are illustrative; adjust them to match the actual project structure.*

## ⚙️ Installation and Setup

Follow these steps to run the project locally.

1. Clone the repository:

   ```bash
   git clone https://github.com/iamriyazshaik45/QuotesApp.git
   ```

2. Open Android Studio.

3. Select **Open** and choose the cloned project directory.

4. Allow Gradle to sync and download the required dependencies.

5. Connect an Android device or start an emulator.

6. Click **Run** to build and launch the application.

## 📋 Requirements

- Android Studio
- Kotlin
- Android SDK
- Internet connection for remote API requests

## 👨‍💻 Developer

**Riyaz Shaik**

GitHub: https://github.com/iamriyazshaik45

## 📄 License

This project is currently shared for demonstration and evaluation purposes. Please contact the repository owner for permission before redistributing or reusing the source code.
