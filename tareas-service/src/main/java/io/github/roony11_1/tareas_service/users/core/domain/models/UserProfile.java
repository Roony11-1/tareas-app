package io.github.roony11_1.tareas_service.users.core.domain.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class UserProfile 
{
    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(length = 255, unique = true)
    private String email;

    protected UserProfile()
    {
    }

    public UserProfile(String displayName, String email)
    {
        this.displayName = displayName;
        this.email = email;
    }

    public void update(String displayName, String email)
    {
        if (displayName != null)
            this.displayName = displayName;

        if (email != null)
            this.email = email;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public String getEmail()
    {
        return email;
    }
}