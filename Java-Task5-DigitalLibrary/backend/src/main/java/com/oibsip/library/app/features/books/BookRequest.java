package com.oibsip.library.app.features.books;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Enter the title") @Size(max = 200, message = "Title is too long") String title,
        @NotBlank(message = "Enter the author") @Size(max = 200, message = "Author is too long") String author,
        @NotBlank(message = "Enter the ISBN")
        @Pattern(regexp = "\\d{9}[\\dX]|\\d{13}", message = "An ISBN has 10 or 13 digits, without dashes") String isbn,
        @NotBlank(message = "Enter the category") @Size(max = 60, message = "Category is too long") String category,
        @NotNull(message = "Enter the quantity") @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 10000, message = "Quantity is too large") Integer quantity) {}
