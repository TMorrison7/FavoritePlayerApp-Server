package app.dto.favoritedto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FavoriteRequest(@NotNull FavoriteType type, @NotNull @Positive Long targetId) {
}
