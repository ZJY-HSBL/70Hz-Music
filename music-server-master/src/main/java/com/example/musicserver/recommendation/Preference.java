package com.example.musicserver.recommendation;

/** A favorite, independent of whether the item is a song or a playlist. */
public record Preference(int userId, int itemId) {}
