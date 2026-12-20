/*
 * _________               .__        .__   _____                    .___
 * /   _____/ ____   ____  |__|____   |  | /     \  ____   ____   __| _/______
 * \_____  \ /  _ \_/ ___\ |  \__  \  |  |/  \ /  \/  _ \ /  _ \ / __ |/  ___/
 * /        (  <_> )  \___|  |/ __ \_|  /    Y    (  <_> |  <_> ) /_/ |\___ \
 * /_______  /\____/ \___  >__(____  /____/\____|__  /\____/ \____/\____ /____  >
 *         \/            \/        \/              \/                    \/
 *
 * Created by SocialMoods · 2026
 * Telegram  @socialmoods
 * Discord   socialmoods
 */

package ru.SocialMoods.Upgrader.utils.result;

import lombok.Getter;

@Getter
public class Result<T> {
    private final T result;
    private final boolean success;

    public Result(T result, boolean success) {
        if (result == null) throw new IllegalArgumentException("Result cannot be null");
        this.result = result;
        this.success = success;
    }

    public static <T> Result<T> success(T result) {
        return new Result<>(result, true);
    }

    public static <T> Result<T> failure(T result) {
        return new Result<>(result, false);
    }

    public boolean isFailure() {
        return !success;
    }
}
