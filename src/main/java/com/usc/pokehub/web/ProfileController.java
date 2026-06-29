package com.usc.pokehub.web;

import com.usc.pokehub.domain.PokemonType;
import com.usc.pokehub.domain.TrainerUser;
import com.usc.pokehub.service.PokemonService;
import com.usc.pokehub.service.TrainerTeamService;
import com.usc.pokehub.service.TrainerUserService;
import com.usc.pokehub.service.TypeChartService;
import com.usc.pokehub.web.dto.PasswordChangeForm;
import com.usc.pokehub.web.dto.ProfileUpdateForm;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Controller
public class ProfileController {

    private static final String PROFILE_IMAGE_FOLDER = "/img/General/fotos-perfil/";
    private static final String PROFILE_IMAGE_RESOURCE_PATTERN = "classpath:/static/img/General/fotos-perfil/*";

    private final TrainerUserService trainerUserService;
    private final TrainerTeamService trainerTeamService;
    private final PokemonService pokemonService;
    private final TypeChartService typeChartService;
    private final ResourcePatternResolver resourcePatternResolver = new PathMatchingResourcePatternResolver();

    public ProfileController(TrainerUserService trainerUserService,
                             TrainerTeamService trainerTeamService,
                             PokemonService pokemonService,
                             TypeChartService typeChartService) {
        this.trainerUserService = trainerUserService;
        this.trainerTeamService = trainerTeamService;
        this.pokemonService = pokemonService;
        this.typeChartService = typeChartService;
    }

    @GetMapping("/perfil")
    public String perfil(Authentication authentication, Model model) {
        addProfileAttributes(authentication.getName(), model);
        return "perfil";
    }

    @PostMapping("/perfil/datos")
    public String actualizarDatos(@Valid @ModelAttribute("profileUpdateForm") ProfileUpdateForm profileUpdateForm,
                                  BindingResult bindingResult,
                                  Authentication authentication,
                                  Model model) {
        validateProfileUpdateForm(profileUpdateForm, authentication.getName(), bindingResult);

        if (bindingResult.hasErrors()) {
            addProfileAttributes(authentication.getName(), model);
            return "perfil";
        }

        try {
            trainerUserService.updateProfile(
                    authentication.getName(),
                    profileUpdateForm.getEmail(),
                    profileUpdateForm.getGender(),
                    profileUpdateForm.getBirthDate(),
                    profileUpdateForm.getFavoriteTypeCode()
            );
        } catch (DataIntegrityViolationException exception) {
            bindingResult.rejectValue("email", "profile.email",
                    "Ese correo electronico ya esta registrado.");
            addProfileAttributes(authentication.getName(), model);
            return "perfil";
        }

        return "redirect:/perfil?updated";
    }

    @PostMapping("/perfil/password")
    public String cambiarPassword(@Valid @ModelAttribute("passwordChangeForm") PasswordChangeForm passwordChangeForm,
                                  BindingResult bindingResult,
                                  Authentication authentication,
                                  Model model) {
        validatePasswordChangeForm(passwordChangeForm, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("passwordModalOpen", true);
            addProfileAttributes(authentication.getName(), model);
            return "perfil";
        }

        try {
            trainerUserService.changePassword(
                    authentication.getName(),
                    passwordChangeForm.getCurrentPassword(),
                    passwordChangeForm.getNewPassword()
            );
        } catch (IllegalArgumentException exception) {
            bindingResult.rejectValue("currentPassword", "profile.currentPassword",
                    exception.getMessage());
            model.addAttribute("passwordModalOpen", true);
            addProfileAttributes(authentication.getName(), model);
            return "perfil";
        }

        return "redirect:/perfil?passwordChanged";
    }

    @PostMapping("/perfil/imagen")
    public String cambiarImagen(@RequestParam String profileImagePath,
                                Authentication authentication) {
        if (!isAllowedProfileImage(profileImagePath)) {
            return "redirect:/perfil?imageError";
        }

        trainerUserService.changeProfileImage(authentication.getName(), profileImagePath);
        return "redirect:/perfil?imageChanged";
    }

    @PostMapping("/perfil/equipo")
    public String actualizarEquipo(@RequestParam int slotNumber,
                                   @RequestParam(required = false) Integer pokemonNumber,
                                   Authentication authentication) {
        if (pokemonNumber == null) {
            trainerTeamService.clearPokemonInSlot(authentication.getName(), slotNumber);
        } else {
            trainerTeamService.savePokemonInSlot(authentication.getName(), slotNumber, pokemonNumber);
        }

        return "redirect:/perfil?teamUpdated";
    }

    private void addProfileAttributes(String username, Model model) {
        TrainerUser profileUser = trainerUserService.findRequiredByUsername(username);
        List<PokemonType> types = typeChartService.findAllTypes();
        List<TrainerTeamService.TeamSlot> teamSlots = trainerTeamService.findProfileSlots(username);

        model.addAttribute("profileUser", profileUser);
        model.addAttribute("types", types);
        model.addAttribute("favoriteTypeName", findFavoriteTypeName(profileUser, types));
        model.addAttribute("pokemonList", pokemonService.findAllPokemon());
        model.addAttribute("teamSlots", teamSlots);
        model.addAttribute("hasTeamPokemon", teamSlots.stream().anyMatch(TrainerTeamService.TeamSlot::hasPokemon));
        model.addAttribute("profileImageOptions", findProfileImageOptions());

        if (!model.containsAttribute("profileUpdateForm")) {
            model.addAttribute("profileUpdateForm", buildProfileUpdateForm(profileUser));
        }

        if (!model.containsAttribute("passwordChangeForm")) {
            model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        }
    }

    private ProfileUpdateForm buildProfileUpdateForm(TrainerUser trainerUser) {
        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setEmail(trainerUser.getEmail());
        form.setGender(trainerUser.getGender());
        form.setBirthDate(trainerUser.getBirthDate());
        form.setFavoriteTypeCode(trainerUser.getFavoriteTypeCode());

        return form;
    }

    private void validateProfileUpdateForm(ProfileUpdateForm profileUpdateForm, String username,
                                           BindingResult bindingResult) {
        if (!bindingResult.hasFieldErrors("email")
                && trainerUserService.existsByEmailForAnotherUser(profileUpdateForm.getEmail(), username)) {
            bindingResult.rejectValue("email", "profile.email",
                    "Ese correo electronico ya esta registrado.");
        }

        if (!bindingResult.hasFieldErrors("favoriteTypeCode")
                && profileUpdateForm.getFavoriteTypeCode() != null
                && !profileUpdateForm.getFavoriteTypeCode().isBlank()
                && !isKnownType(profileUpdateForm.getFavoriteTypeCode())) {
            bindingResult.rejectValue("favoriteTypeCode", "profile.favoriteTypeCode",
                    "Selecciona un tipo Pokemon valido.");
        }
    }

    private void validatePasswordChangeForm(PasswordChangeForm passwordChangeForm, BindingResult bindingResult) {
        if (!bindingResult.hasFieldErrors("newPassword")
                && !bindingResult.hasFieldErrors("newPasswordConfirmation")
                && passwordChangeForm.getNewPassword() != null
                && !passwordChangeForm.getNewPassword().equals(passwordChangeForm.getNewPasswordConfirmation())) {
            bindingResult.rejectValue("newPasswordConfirmation", "profile.newPasswordConfirmation",
                    "La confirmación de la contraseña no coincide.");
        }
    }

    private boolean isKnownType(String typeCode) {
        return typeChartService.findAllTypes().stream()
                .map(PokemonType::getCode)
                .anyMatch(code -> code.equalsIgnoreCase(typeCode));
    }

    private String findFavoriteTypeName(TrainerUser profileUser, List<PokemonType> types) {
        if (profileUser.getFavoriteTypeCode() == null || profileUser.getFavoriteTypeCode().isBlank()) {
            return "No especificado";
        }

        return types.stream()
                .filter(type -> type.getCode().equalsIgnoreCase(profileUser.getFavoriteTypeCode()))
                .map(PokemonType::getDisplayName)
                .findFirst()
                .orElse("No especificado");
    }

    private boolean isAllowedProfileImage(String profileImagePath) {
        return findProfileImageOptions().stream()
                .map(ProfileImageOption::path)
                .anyMatch(path -> path.equals(profileImagePath));
    }

    private List<ProfileImageOption> findProfileImageOptions() {
        try {
            List<ProfileImageOption> options = List.of(resourcePatternResolver.getResources(PROFILE_IMAGE_RESOURCE_PATTERN)).stream()
                    .filter(Resource::exists)
                    .map(Resource::getFilename)
                    .filter(filename -> filename != null && isImageFilename(filename))
                    .sorted(Comparator.naturalOrder())
                    .map(filename -> new ProfileImageOption(PROFILE_IMAGE_FOLDER + filename, buildImageLabel(filename)))
                    .toList();

            return options.isEmpty()
                    ? List.of(new ProfileImageOption(TrainerUser.DEFAULT_PROFILE_IMAGE_PATH, "Imagen por defecto"))
                    : options;
        } catch (IOException exception) {
            return List.of(new ProfileImageOption(TrainerUser.DEFAULT_PROFILE_IMAGE_PATH, "Imagen por defecto"));
        }
    }

    private boolean isImageFilename(String filename) {
        String lowerFilename = filename.toLowerCase(Locale.ROOT);
        return lowerFilename.endsWith(".png")
                || lowerFilename.endsWith(".jpg")
                || lowerFilename.endsWith(".jpeg")
                || lowerFilename.endsWith(".webp");
    }

    private String buildImageLabel(String filename) {
        int extensionIndex = filename.lastIndexOf('.');
        String filenameWithoutExtension = extensionIndex > 0 ? filename.substring(0, extensionIndex) : filename;
        return filenameWithoutExtension.replace('-', ' ');
    }

    public record ProfileImageOption(String path, String label) {
    }
}
