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
