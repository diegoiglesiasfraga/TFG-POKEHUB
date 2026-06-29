package com.usc.pokehub.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class ProfileUpdateForm {

    @NotBlank(message = "El correo electronico es obligatorio.")
    @Email(message = "Introduce un correo electronico valido.")
    @Size(max = 120, message = "El correo electronico no puede superar los 120 caracteres.")
    private String email;

    @Size(max = 30, message = "El genero no puede superar los 30 caracteres.")
    private String gender;

    @Past(message = "La fecha de nacimiento debe ser anterior a hoy.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @Size(max = 30, message = "El tipo favorito no puede superar los 30 caracteres.")
    private String favoriteTypeCode;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
