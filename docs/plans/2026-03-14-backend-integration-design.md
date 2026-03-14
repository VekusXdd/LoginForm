# Backend Integration Design

## Context

Educational Android registration form project needs server-side validation via ASP.NET (.NET 8) Minimal API with FluentValidation. Backend added as monorepo alongside existing Android project. No database — validation only.

## Monorepo Structure

```
LoginForm/
├── app/                        ← Android (existing)
├── backend/                    ← ASP.NET Minimal API (new)
│   ├── Program.cs
│   ├── Models/RegisterRequest.cs
│   ├── Validators/RegisterRequestValidator.cs
│   ├── backend.csproj
│   └── Dockerfile
├── docker-compose.yml          ← orchestrates backend
├── Dockerfile                  ← Android build (existing)
└── ...existing files...
```

## Backend API

### POST /api/register

**Request:**
```json
{ "email": "user@example.com", "password": "123456", "confirmPassword": "123456" }
```

**Success (200):**
```json
{ "message": "Регистрация успешна" }
```

**Validation Error (400):**
```json
{ "errors": { "Email": ["Некорректный email"], "Password": ["Минимум 6 символов"] } }
```

### FluentValidation Rules

- Email: NotEmpty, valid email format
- Password: NotEmpty, MinimumLength(6)
- ConfirmPassword: NotEmpty, Equal(Password)

## Android Changes

- Add Retrofit + Gson dependencies
- ApiService.kt — Retrofit interface for POST /api/register
- ApiClient.kt — Retrofit instance (base URL: http://10.0.2.2:5000)
- Update RegistrationViewModel — send data to server, handle server errors
- AndroidManifest: usesCleartextTraffic=true

## Docker

- backend/Dockerfile: multi-stage .NET 8 build (SDK → runtime)
- docker-compose.yml: backend service on port 5000
