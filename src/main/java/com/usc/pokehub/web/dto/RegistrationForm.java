package com.usc.pokehub.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class RegistrationForm {

    @NotBlank(message = "El nombre de usuario es obligatorio.")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres.")
    private String username;

    @NotBlank(message = "El correo electronico es obligatorio.")
    @Email(message = "Introduce un correo electronico valido.")
    @Size(max = 120, message = "El correo electronico no puede superar los 120 caracteres.")
    private String email;

    @NotBlank(message = "Debes confirmar el correo electronico.")
    @Email(message = "Introduce un correo electronico valido.")
    @Size(max = 120, message = "El correo electronico no puede superar los 120 caracteres.")
    private String emailConfirmation;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s]).{8,50}$",
            message = "La contraseña debe tener entre 8 y 50 caracteres, con mayúscula, minúscula, número y símbolo."
    )
    private String password;

    @Size(max = 30, message = "El genero no puede superar los 30 caracteres.")
    private String gender;

    @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @Size(max = 30, message = "El tipo favorito no puede superar los 30 caracteres.")
    private String favoriteTypeCode;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmailConfirmation() {
        return emailConfirmation;
    }

    public void setEmailConfirmation(String emailConfirmation) {
        this.emailConfirmation = emailConfirmation;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getFavoriteTypeCode() {
        return favoriteTypeCode;
    }

    public void setFavoriteTypeCode(String favoriteTypeCode) {
        this.favoriteTypeCode = favoriteTypeCode;
    }
}
