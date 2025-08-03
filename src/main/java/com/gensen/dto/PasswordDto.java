package com.gensen.dto;

import jakarta.validation.constraints.NotBlank;

public class PasswordDto {
    private Long id;

    @NotBlank(message = "Nome do site é obrigatório")
    private String siteName;

    private String siteUrl;

    @NotBlank(message = "Email é obrigatório")
    private String email;

    @NotBlank(message = "Username é obrigatório")
    private String username;

    @NotBlank(message = "Senha é obrigatória")
    private String password;

    public PasswordDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }

    public String getSiteUrl() { return siteUrl; }
    public void setSiteUrl(String siteUrl) { this.siteUrl = siteUrl; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}