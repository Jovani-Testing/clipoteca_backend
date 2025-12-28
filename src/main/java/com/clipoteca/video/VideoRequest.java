package com.clipoteca.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VideoRequest(
        String title,
        @NotBlank String url,
        @NotNull UUID categoryId,
        String note
) {
}
