package com.store.common.validation;

import com.store.application.dto.request.UserRegistrationRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchValidatorImpl implements ConstraintValidator<PasswordMatch, UserRegistrationRequest> {

    @Override
    public void initialize(PasswordMatch constraintAnnotation) {
    }

    @Override
    public boolean isValid(UserRegistrationRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        
        if (request.getPassword() == null || request.getConfirmPassword() == null) {
            return false;
        }
        
        return request.getPassword().equals(request.getConfirmPassword());
    }
}
