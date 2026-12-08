package de.clickism.clickcommon.util;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Represents the result of an operation that can either succeed with a value or fail with an error.
 *
 * @param <T> the type of the value in case of success
 */
public class Result<T> {
    private final @Nullable T value;
    private final @Nullable Throwable error;

    /**
     * Constructs a Result with the given value and error.
     *
     * @param value the value of the result, or null if it is a failure
     * @param error the error of the result, or null
     */
    protected Result(@Nullable T value, @Nullable Throwable error) {
        this.value = value;
        this.error = error;
    }

    /**
     * Creates a successful Result with the given value.
     *
     * @param value the value of the successful result
     * @param <T>   the type of the value
     * @return a successful Result containing the value
     */
    public static <T> Result<T> success(T value) {
        return new Result<>(Objects.requireNonNull(value), null);
    }

    /**
     * Creates a failed Result.
     *
     * @param <T>   the type of the value
     * @return a failed Result containing the error
     */
    public static <T> Result<T> failure() {
        return new Result<>(null, null);
    }

    /**
     * Creates a failed Result with the given error.
     *
     * @param error the error of the failed result
     * @param <T>   the type of the value
     * @return a failed Result containing the error
     */
    public static <T> Result<T> failure(Throwable error) {
        return new Result<>(null, error);
    }

    /**
     * Creates a failed Result with the given message.
     *
     * @param message the error message of the failed result
     * @param <T>     the type of the value
     * @return a failed Result containing the error message
     */
    public static <T> Result<T> failure(String message) {
        return new Result<>(null, new RuntimeException(message));
    }

    /**
     * Creates a failed Result with the given message and error.
     *
     * @param message the error message of the failed result
     * @param error   the error of the failed result
     * @param <T>     the type of the value
     * @return a failed Result containing the error message and error
     */
    public static <T> Result<T> failure(String message, Throwable error) {
        return new Result<>(null, new RuntimeException(message, error));
    }

    /**
     * Checks if the Result is a success.
     *
     * @return true if the Result is a success, false otherwise
     */
    public boolean isSuccess() {
        return value != null;
    }

    /**
     * Checks if the Result is a failure.
     *
     * @return true if the Result is a failure, false otherwise
     */
    public boolean isFailure() {
        return value == null;
    }

    /**
     * Executes the given consumer if the Result is a success.
     *
     * @param consumer the consumer to execute if the Result is a success
     */
    public void ifSuccess(Consumer<T> consumer) {
        if (isSuccess()) {
            consumer.accept(value);
        }
    }

    /**
     * Executes the given consumer if the Result is a failure.
     *
     * @param consumer the consumer to execute if the Result is a failure
     */
    public void ifFailure(Consumer<Throwable> consumer) {
        if (isFailure() && error != null) {
            consumer.accept(error);
        }
    }

    /**
     * Returns the value of the Result if it is a success, or null if it is a failure.
     *
     * @return the value of the Result, or null if it is a failure
     */
    public @Nullable T orNull() {
        return value;
    }

    /**
     * Returns the value of the Result if it is a success, or the given other value if it is a failure.
     *
     * @param other the value to return if the Result is a failure
     * @return the value of the Result, or the given other value if it is a failure
     */
    public T orElse(T other) {
        return value != null
            ? value
            : other;
    }

    /**
     * Returns the value of the Result if it is a success, or throws a RuntimeException if it is a failure.
     *
     * @return the value of the Result
     * @throws RuntimeException if the Result is a failure
     */
    public T orElseThrow() {
        if (value == null) {
            if (error != null) {
                throw new RuntimeException("Result is a failure", error);
            }
            throw new RuntimeException("Result is a failure");
        }
        return value;
    }

    public @Nullable Throwable error() {
        return error;
    }
}
