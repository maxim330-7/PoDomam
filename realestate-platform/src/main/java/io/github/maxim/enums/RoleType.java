package io.github.maxim.enums;

import lombok.Getter;

@Getter
public enum RoleType implements HasId {
    USER(1L), MODERATOR(2L), ADMIN(3L);

    private final Long id;
    RoleType(Long id) { this.id = id; }
}
