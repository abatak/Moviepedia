
# Moviepedia

Moviepedia is a production-ready Android application built with a focus on modern development practices, scalability, and Clean Architecture. It utilizes the TMDB API to provide a comprehensive database of movies, TV shows, and industry professionals.

<br>
<br>

**Google Play Store:** [Get it on Google Play](https://play.google.com/store/apps/details?id=com.batakantonio.moviepedia)


<br><br>

## Features

 * Multi-Parametric Search: Queries movies, TV series, actors, and directors simultaneously.

  *  Deep Linking: Integration with YouTube for trailers and media previews.

  *  Relational Navigation: Users can navigate from titles to cast members and back to their respective filmographies.

  *  Persistent User Data: Local "Favorites" system utilizing Room.

  *  Dynamic Discovery: Trending, Top Rated, and Upcoming content categories.

<br><br>

## Architecture & Design

The project is built using Clean Architecture to ensure a high degree of testability and maintainability. It is divided into three distinct layers:

   * Presentation: Jetpack Compose with MVVM. State management is handled via Kotlin Flow and collectAsStateWithLifecycle.

   * Domain: Pure Kotlin layer containing business logic and repository abstractions.

   * Data: Implementation of repositories using Ktor for networking and Room for local caching/persistence.

<br><br>

## Technical Stack

   * Language: Kotlin 

   * Asynchronous Logic: Coroutines & Flow

  *  Dependency Injection: Dagger Hilt

   * UI Framework: Jetpack Compose

  *  Networking: Ktor (Client-side multiplatform engine)

  *  Local Database: Room Library

   * Image Loading: Coil

  *  Navigation: Navigation 3 

 *   API: TMDB (The Movie Database)

<br><br>

## Testing

A robust testing environment is implemented to ensure logic integrity:

   * Unit Testing: Focused on ViewModels and Use Cases using JUnit and Mockito.

  *  Instrumented Testing: On-device UI testing using AndroidJUnitRunner and a custom HiltTestApplication to provide mocked dependencies during test execution.

<br><br>

## Installation & Setup

* Clone the repository:
    git clone https://github.com/abatak/Moviepedia.git

* Open the project in Android Studio.

* Log in or sign up at The Movie Database (TMDB): https://www.themoviedb.org/

* Navigate to Settings > API from your profile menu.

* Click Create and select Developer to generate your API Key (v3 auth).


 *   In the project root, create a file named secret.properties

 *   Add your key to the file exactly like this:
     TMDB_API_KEY="your_api_key_here"

 *   Sync Gradle and run the :app module.

   
