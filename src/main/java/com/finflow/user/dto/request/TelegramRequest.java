package com.finflow.user.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TelegramRequest {

    // Telegram chatId: musbat yoki manfiy butun son (string sifatida)
    @NotBlank(message = "chatId is required")
    @Pattern(regexp = "^-?\\d+$", message = "chatId must be a valid Telegram chat ID")
    private String chatId;
}