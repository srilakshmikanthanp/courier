package com.srilakshmikanthanp.courier.playground.tag.controller;

import com.srilakshmikanthanp.courier.playground.tag.Tag;

import java.time.Instant;

public record TagResponseDto(String name, Instant updatedAt) {
  static TagResponseDto of(Tag tag) {
    return new TagResponseDto(tag.getName(), tag.getUpdatedAt());
  }
}
