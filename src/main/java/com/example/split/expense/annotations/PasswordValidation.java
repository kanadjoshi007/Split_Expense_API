package com.example.split.expense.annotations;

import com.example.split.expense.validators.PasswordConstraintsValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordConstraintsValidator.class)
public @interface PasswordValidation {

    public @interface Password {

        String message() default "Invalid password!";

        Class<?>[] groups() default {};

        Class<? extends Payload>[] payload() default {};

    }

}
