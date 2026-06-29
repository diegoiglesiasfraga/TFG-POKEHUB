package com.usc.pokehub.web;

import com.usc.pokehub.domain.PokemonType;
import com.usc.pokehub.service.TrainerUserService;
import com.usc.pokehub.service.TypeChartService;
import com.usc.pokehub.web.dto.RegistrationForm;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final TrainerUserService trainerUserService;
    private final TypeChartService typeChartService;

    public AuthController(TrainerUserService trainerUserService, TypeChartService typeChartService) {
        this.trainerUserService = trainerUserService;
        this.typeChartService = typeChartService;
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/perfil";
        }

        return "login";
    }

    @GetMapping("/registro")
    public String registro(Model model, Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/perfil";
        }

        if (!model.containsAttribute("registrationForm")) {
            model.addAttribute("registrationForm", new RegistrationForm());
        }

        addRegistrationAttributes(model);
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute("registrationForm") RegistrationForm registrationForm,
                                   BindingResult bindingResult,
                                   Authentication authentication,
                                   Model model) {
        if (isAuthenticated(authentication)) {
            return "redirect:/perfil";
        }

        validateRegistrationForm(registrationForm, bindingResult);

        if (bindingResult.hasErrors()) {
            addRegistrationAttributes(model);
            return "registro";
        }

        try {
            trainerUserService.registerUser(
                    registrationForm.getUsername(),
                    registrationForm.getEmail(),
                    registrationForm.getPassword(),
                    registrationForm.getGender(),
                    registrationForm.getBirthDate(),
                    registrationForm.getFavoriteTypeCode()
            );
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("registration.failed",
                    "No se pudo completar el registro. Revisa los datos e intentalo de nuevo.");
            addRegistrationAttributes(model);
            return "registro";
        }

        return "redirect:/login?registered";
    }

    private void validateRegistrationForm(RegistrationForm registrationForm, BindingResult bindingResult) {
        if (!bindingResult.hasFieldErrors("email")
                && !bindingResult.hasFieldErrors("emailConfirmation")
                && registrationForm.getEmail() != null
                && !registrationForm.getEmail().equalsIgnoreCase(registrationForm.getEmailConfirmation())) {
            bindingResult.rejectValue("emailConfirmation", "registration.emailConfirmation",
                    "La confirmacion del correo no coincide.");
        }

        if (!bindingResult.hasFieldErrors("username")
                && trainerUserService.existsByUsername(registrationForm.getUsername())) {
            bindingResult.rejectValue("username", "registration.username",
                    "Ese nombre de usuario ya esta en uso.");
        }

        if (!bindingResult.hasFieldErrors("email")
                && trainerUserService.existsByEmail(registrationForm.getEmail())) {
            bindingResult.rejectValue("email", "registration.email",
                    "Ese correo electronico ya esta registrado.");
        }

        if (!bindingResult.hasFieldErrors("favoriteTypeCode")
                && registrationForm.getFavoriteTypeCode() != null
                && !registrationForm.getFavoriteTypeCode().isBlank()
                && !isKnownType(registrationForm.getFavoriteTypeCode())) {
            bindingResult.rejectValue("favoriteTypeCode", "registration.favoriteTypeCode",
                    "Selecciona un tipo Pokemon valido.");
        }
    }

    private void addRegistrationAttributes(Model model) {
        model.addAttribute("types", typeChartService.findAllTypes());
    }

    private boolean isKnownType(String typeCode) {
        return typeChartService.findAllTypes().stream()
                .map(PokemonType::getCode)
                .anyMatch(code -> code.equalsIgnoreCase(typeCode));
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
