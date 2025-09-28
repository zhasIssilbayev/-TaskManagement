package kz.zhasissilbayev.taskservice.web;

import java.time.LocalDateTime;

public record ErrorResponseDto(
        String error,
        String message,
        LocalDateTime errorTime
) {
}
