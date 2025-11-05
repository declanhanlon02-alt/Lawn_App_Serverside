package com.lawn.main.dto;

import java.time.LocalDateTime;

public record PhotoDto(Integer id, String filename, String contentType, LocalDateTime uploadedAt) { }

