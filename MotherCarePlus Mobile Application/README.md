# MotherCarePlus

## Project Overview
MotherCarePlus is a comprehensive mobile health solution for maternal care, consisting of an Android mobile application and a Spring Boot backend API. The app allows mothers and midwives to manage pregnancies, health records, appointments, reminders, and vaccination schedules.

## Architecture
- **Android Mobile Application** (Java, Retrofit) – Handles UI, local data handling, and communicates with the backend via REST.
- **Spring Boot Backend** (Java, Maven) – Exposes RESTful services for authentication, mother profiles, appointments, health records, and reminders. Runs locally on port `8080`.
- **Database** – Uses Spring Data JPA (e.g., MySQL/H2) to persist mothers, health records, pregnancies, appointments, and reminders.

## Prerequisites
- **Java 17+**
- **Android Studio (or IntelliJ IDEA) with Android SDK**
- **Maven** (included via `mvnw` wrapper)
- **MySQL** (or configure H2 in `application.properties`)
- **Internet connection** for Gradle dependencies

## Backend Setup (Spring Boot)
1. Open the `MotherCareAPI-SpringBoot` folder in your IDE.
2. Update `src/main/resources/application.properties` with your DB credentials.
3. Build the project:
   ```
   cd "C:/wamp64/www/MotherCarePlus/MotherCareAPI-SpringBoot"
   ./mvnw.cmd package -DskipTests
   ```
4. Run the JAR:
   ```
   java -jar target/mothercare-api-0.0.1-SNAPSHOT.jar
   ```
5. The API will be available at `http://localhost:8080/api/`.

### Key API Endpoints
| Method | URL | Description |
|--------|-----|-------------|
| `POST` | `/api/auth/login` | Authenticate user and receive JWT |
| `POST` | `/api/mothers/register` | Register a new mother |
| `GET`  | `/api/mothers/{motherId}/dashboard` | Retrieve dashboard data (pregnancy, health record, appointments) |
| `PUT`  | `/api/mothers/{motherId}/pregnancy` | Update pregnancy details |
| `POST` | `/api/mothers/{motherId}/visit` | Record a prenatal visit |
| `POST` | `/api/mothers/{motherId}/appointment` | Book an appointment |
| `GET`  | `/api/mothers/{motherId}/reminders` | List reminders |
| `GET`  | `/api/mothers/{motherId}/vaccinations` | List vaccination schedule |

## Mobile Application Setup (Android)
1. Open **MobileApplication** in Android Studio.
2. Ensure the Gradle sync succeeds (it will download required libraries).
3. Configure the backend base URL in `RetrofitClient.java`:
   ```java
   private static final String BASE_URL = BuildConfig.DEBUG ? "http://10.0.2.2:8080/" : "http://your-production-host/";
   ```
   - Use `10.0.2.2` when running the emulator; change to your machine IP for a real device.
4. Build and run the app on an emulator or device.
5. Login with the credentials created via the backend registration endpoint, or register a new mother through the app.

## Project Structure
```
MotherCarePlus/
├─ MotherCareAPI-SpringBoot/      # Spring Boot backend
│   ├─ src/main/java/com/nibm/mothercare/controller
│   ├─ src/main/java/com/nibm/mothercare/service
│   └─ src/main/resources/application.properties
│
├─ MotherCarePlus Mobile Application/
│   └─ MobileApplication/app/src/main/java/com/nibm/mothercare
│       ├─ activities (LoginActivity, MotherDashboardActivity, ...)
│       ├─ ApiService.java (Retrofit definitions)
│       └─ models (Mother, Pregnancy, HealthRecord, ...)
└─ README.md
```

## Screenshots
![App Home Screen](file:///C:/Users/Asus/.gemini/antigravity-ide/brain/ae00761c-ae4c-405b-91cf-6de5dd31069a/media_1792825577744.jpg)

## Running the Full System
1. Start the backend as described above.
2. Launch the Android app.
3. The app will automatically fetch data from the backend and display the mother's dashboard.

## Contributing
- Fork the repository.
- Create a feature branch.
- Ensure both backend (`mvn test`) and Android (`./gradlew test`) pass.
- Submit a pull request.

## License
This project is licensed under the MIT License.