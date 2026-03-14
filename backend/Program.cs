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
