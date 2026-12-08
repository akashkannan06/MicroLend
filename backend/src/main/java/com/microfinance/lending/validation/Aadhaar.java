package com.microfinance.lending.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({FIELD})
@Retention(RUNTIME)
@Constraint(validatedBy = VerhoeffValidator.class)
@Documented
public @interface Aadhaar {
    String message() default "Invalid Aadhaar number";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
