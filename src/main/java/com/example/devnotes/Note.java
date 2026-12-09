package com.example.devnotes;

import java.time.Instant;

public record Note(Long id, String text, Instant createdAt) {
}
