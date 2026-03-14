# Backend Integration Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add ASP.NET Minimal API backend with FluentValidation for server-side registration validation, integrate Android app via Retrofit, dockerize backend.

**Architecture:** Backend is a single .NET 8 Minimal API project in `backend/` folder (monorepo). One POST endpoint validates registration data via FluentValidation and returns success/errors. Android app sends data via Retrofit, displays server errors. No database.

**Tech Stack:** ASP.NET .NET 8 Minimal API, FluentValidation, Retrofit 2 + Gson, Docker

---

### Task 1: Scaffold ASP.NET Backend Project

**Files:**
- Create: `backend/backend.csproj`
- Create: `backend/Program.cs`
- Create: `backend/Models/RegisterRequest.cs`
- Create: `backend/Validators/RegisterRequestValidator.cs`
- Create: `backend/Properties/launchSettings.json`

**Step 1: Create backend project via dotnet CLI**

```bash
cd C:/dev/android/LoginForm
dotnet new web -n backend -o backend --no-https
```

**Step 2: Add FluentValidation NuGet package**

```bash
cd C:/dev/android/LoginForm/backend
dotnet add package FluentValidation
```

**Step 3: Create `backend/Models/RegisterRequest.cs`**

```csharp
namespace backend.Models;

public class RegisterRequest
{
    public string Email { get; set; } = "";
    public string Password { get; set; } = "";
    public string ConfirmPassword { get; set; } = "";
}
```

**Step 4: Create `backend/Validators/RegisterRequestValidator.cs`**

```csharp
using backend.Models;
using FluentValidation;

namespace backend.Validators;

public class RegisterRequestValidator : AbstractValidator<RegisterRequest>
{
    public RegisterRequestValidator()
    {
        RuleFor(x => x.Email)
            .NotEmpty().WithMessage("Введите email")
            .EmailAddress().WithMessage("Некорректный email");

        RuleFor(x => x.Password)
            .NotEmpty().WithMessage("Введите пароль")
            .MinimumLength(6).WithMessage("Минимум 6 символов");

        RuleFor(x => x.ConfirmPassword)
            .NotEmpty().WithMessage("Подтвердите пароль")
            .Equal(x => x.Password).WithMessage("Пароли не совпадают");
    }
}
```

**Step 5: Write `backend/Program.cs` with Minimal API endpoint**

```csharp
using backend.Models;
using backend.Validators;

var builder = WebApplication.CreateBuilder(args);
var app = builder.Build();

app.MapPost("/api/register", (RegisterRequest request) =>
{
    var validator = new RegisterRequestValidator();
    var result = validator.Validate(request);

    if (!result.IsValid)
    {
        var errors = result.Errors
            .GroupBy(e => e.PropertyName)
            .ToDictionary(g => g.Key, g => g.Select(e => e.ErrorMessage).ToArray());

        return Results.BadRequest(new { errors });
    }

    return Results.Ok(new { message = "Регистрация успешна" });
});

app.Run();
```

**Step 6: Update launchSettings.json to use port 5000**

Edit `backend/Properties/launchSettings.json` — set `applicationUrl` to `http://0.0.0.0:5000`.

**Step 7: Verify backend builds and runs**

```bash
cd C:/dev/android/LoginForm/backend
dotnet build
```

Expected: Build succeeded.

```bash
dotnet run &
curl -X POST http://localhost:5000/api/register \
  -H "Content-Type: application/json" \
  -d '{"email":"","password":"","confirmPassword":""}'
```

Expected: 400 with validation errors.

```bash
curl -X POST http://localhost:5000/api/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"123456","confirmPassword":"123456"}'
```

Expected: 200 with `{"message":"Регистрация успешна"}`.

Kill the dotnet process after testing.

**Step 8: Commit**

```bash
git add backend/
git commit -m "feat: add ASP.NET backend with FluentValidation"
```

---

### Task 2: Add Retrofit to Android and Create API Layer

**Files:**
- Modify: `app/build.gradle.kts` (add Retrofit + Gson + coroutines deps)
- Create: `app/src/main/java/com/example/loginform/api/ApiService.kt`
- Create: `app/src/main/java/com/example/loginform/api/ApiClient.kt`
- Create: `app/src/main/java/com/example/loginform/api/RegisterRequest.kt`
- Create: `app/src/main/java/com/example/loginform/api/RegisterResponse.kt`
- Modify: `app/src/main/AndroidManifest.xml` (add usesCleartextTraffic)

**Step 1: Add dependencies to `app/build.gradle.kts`**

Add to the `dependencies` block:

```kotlin
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
```

**Step 2: Create `app/src/main/java/com/example/loginform/api/RegisterRequest.kt`**

```kotlin
package com.example.loginform.api

data class RegisterRequest(
    val email: String,
    val password: String,
    val confirmPassword: String
)
```

**Step 3: Create `app/src/main/java/com/example/loginform/api/RegisterResponse.kt`**

```kotlin
package com.example.loginform.api

data class RegisterResponse(
    val message: String? = null,
    val errors: Map<String, List<String>>? = null
)
```

**Step 4: Create `app/src/main/java/com/example/loginform/api/ApiService.kt`**

```kotlin
package com.example.loginform.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("/api/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
}
```

**Step 5: Create `app/src/main/java/com/example/loginform/api/ApiClient.kt`**

```kotlin
package com.example.loginform.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // 10.0.2.2 = host machine from Android emulator
    private const val BASE_URL = "http://10.0.2.2:5000"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
```

**Step 6: Add `usesCleartextTraffic` to AndroidManifest.xml**

In `app/src/main/AndroidManifest.xml`, add `android:usesCleartextTraffic="true"` to the `<application>` tag.

**Step 7: Build Android to verify dependencies resolve**

```bash
cd C:/dev/android/LoginForm
./gradlew app:compileDebugKotlin --no-daemon
```

Expected: BUILD SUCCESSFUL

**Step 8: Commit**

```bash
git add app/build.gradle.kts app/src/main/java/com/example/loginform/api/ app/src/main/AndroidManifest.xml
git commit -m "feat: add Retrofit API layer for backend integration"
```

---

### Task 3: Update ViewModel to Call Backend

**Files:**
- Modify: `app/src/main/java/com/example/loginform/RegistrationViewModel.kt`

**Step 1: Rewrite `RegistrationViewModel.kt`**

Replace the entire file with:

```kotlin
package com.example.loginform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loginform.api.ApiClient
import com.example.loginform.api.RegisterRequest
import com.example.loginform.api.RegisterResponse
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isRegistrationSuccessful: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null
)

class RegistrationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, confirmPasswordError = null, generalError = null) }
    }

    fun onRegisterClick() {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                isLoading = true,
                isRegistrationSuccessful = false,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                generalError = null
            )
        }

        viewModelScope.launch {
            try {
                val response = ApiClient.apiService.register(
                    RegisterRequest(state.email, state.password, state.confirmPassword)
                )

                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isRegistrationSuccessful = true) }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorResponse = errorBody?.let {
                        Gson().fromJson(it, RegisterResponse::class.java)
                    }
                    val errors = errorResponse?.errors

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = errors?.get("Email")?.firstOrNull(),
                            passwordError = errors?.get("Password")?.firstOrNull(),
                            confirmPasswordError = errors?.get("ConfirmPassword")?.firstOrNull()
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, generalError = "Ошибка сети: ${e.message}")
                }
            }
        }
    }
}
```

**Step 2: Build to verify**

```bash
cd C:/dev/android/LoginForm
./gradlew app:compileDebugKotlin --no-daemon
```

Expected: BUILD SUCCESSFUL

**Step 3: Commit**

```bash
git add app/src/main/java/com/example/loginform/RegistrationViewModel.kt
git commit -m "feat: update ViewModel to call backend API"
```

---

### Task 4: Update UI for Loading and Network Error States

**Files:**
- Modify: `app/src/main/java/com/example/loginform/RegistrationScreen.kt`

**Step 1: Update `RegistrationScreen.kt`**

Add loading indicator on the button and general error display. Replace the `Button` and success section (lines 84-98) with:

```kotlin
        Button(
            onClick = viewModel::onRegisterClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Зарегистрироваться")
            }
        }

        uiState.generalError?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (uiState.isRegistrationSuccessful) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Регистрация успешна!",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyLarge
            )
        }
```

Add these imports at the top of the file:

```kotlin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
```

**Step 2: Build full APK**

```bash
cd C:/dev/android/LoginForm
./gradlew assembleDebug --no-daemon
```

Expected: BUILD SUCCESSFUL

**Step 3: Commit**

```bash
git add app/src/main/java/com/example/loginform/RegistrationScreen.kt
git commit -m "feat: add loading and error states to registration UI"
```

---

### Task 5: Dockerize Backend + docker-compose

**Files:**
- Create: `backend/Dockerfile`
- Create: `docker-compose.yml`

**Step 1: Create `backend/Dockerfile`**

```dockerfile
FROM mcr.microsoft.com/dotnet/sdk:8.0 AS build
WORKDIR /src
COPY backend.csproj .
RUN dotnet restore
COPY . .
RUN dotnet publish -c Release -o /app

FROM mcr.microsoft.com/dotnet/aspnet:8.0
WORKDIR /app
COPY --from=build /app .
ENV ASPNETCORE_URLS=http://+:5000
EXPOSE 5000
ENTRYPOINT ["dotnet", "backend.dll"]
```

**Step 2: Create `docker-compose.yml` in project root**

```yaml
version: "3.8"

services:
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    ports:
      - "5000:5000"
```

**Step 3: Verify Docker build (if Docker available)**

```bash
cd C:/dev/android/LoginForm
docker-compose build
```

Expected: Successfully built

**Step 4: Commit**

```bash
git add backend/Dockerfile docker-compose.yml
git commit -m "feat: add Docker support for backend"
```

---

### Task 6: Final Verification

**Step 1: Start backend**

```bash
cd C:/dev/android/LoginForm/backend
dotnet run
```

**Step 2: Test with curl — validation errors**

```bash
curl -X POST http://localhost:5000/api/register \
  -H "Content-Type: application/json" \
  -d '{"email":"bad","password":"12","confirmPassword":"34"}'
```

Expected: 400 with errors for Email, Password, ConfirmPassword.

**Step 3: Test with curl — success**

```bash
curl -X POST http://localhost:5000/api/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"123456","confirmPassword":"123456"}'
```

Expected: 200 `{"message":"Регистрация успешна"}`

**Step 4: Build Android APK**

```bash
cd C:/dev/android/LoginForm
./gradlew assembleDebug --no-daemon
```

Expected: BUILD SUCCESSFUL

**Step 5: Kill backend process, clean up**

---

## Verification Checklist

- [ ] `dotnet build` succeeds in `backend/`
- [ ] POST /api/register returns 400 for invalid data with FluentValidation errors
- [ ] POST /api/register returns 200 for valid data
- [ ] `./gradlew assembleDebug` succeeds
- [ ] Android RegistrationViewModel calls backend and maps errors to UI
- [ ] RegistrationScreen shows loading spinner during request
- [ ] RegistrationScreen shows network error message on failure
- [ ] `docker-compose build` succeeds (if Docker available)
