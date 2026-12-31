package com.oibsip.library.app.features.members;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;

public record Member(long id, String name, String email, @JsonIgnore String passwordHash, String role, boolean active)
        implements Serializable {}
