package com.musicplayer.services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArtworkServiceTest {

    @Test
    void selectsTheExactTitleAndArtistMatch() {
        String response = """
                {"results":[
                  {"trackName":"Believer","artistName":"Other Artist","artworkUrl100":"https://example.com/other.jpg"},
                  {"trackName":"Believer","artistName":"Imagine Dragons","artworkUrl100":"https://example.com/match.jpg"}
                ]}
                """;

        assertEquals("https://example.com/match.jpg",
                ArtworkService.chooseArtworkUrl(response, "Believer", "Imagine Dragons"));
    }

    @Test
    void returnsNoArtworkWhenNoTitleMatches() {
        String response = """
                {"results":[{"trackName":"Thunder","artistName":"Imagine Dragons",
                "artworkUrl100":"https://example.com/thunder.jpg"}]}
                """;

        assertNull(ArtworkService.chooseArtworkUrl(response, "Believer", "Imagine Dragons"));
    }

    @Test
    void decodesEscapedArtworkUrl() {
        String response = """
                {"results":[{"trackName":"Stay","artistName":"The Kid LAROI",
                "artworkUrl100":"https:\\/\\/example.com\\/stay.jpg"}]}
                """;

        assertEquals("https://example.com/stay.jpg",
                ArtworkService.chooseArtworkUrl(response, "Stay", "The Kid LAROI"));
    }

    @Test
    void requiresAnExactArtistAndTitleMatch() {
        String response = """
                {"results":[
                  {"trackName":"Believer (Live)","artistName":"Imagine Dragons",
                   "artworkUrl100":"https://example.com/live.jpg"},
                  {"trackName":"Believer","artistName":"Another Artist",
                   "artworkUrl100":"https://example.com/other.jpg"}
                ]}
                """;

        assertNull(ArtworkService.chooseArtworkUrl(response, "Believer", "Imagine Dragons"));
    }

    @Test
    void choosesTheLargestArtworkUrlForAnExactMatch() {
        String response = """
                {"results":[{"trackName":"Believer","artistName":"Imagine Dragons",
                "artworkUrl100":"https://example.com/100x100bb.jpg",
                "artworkUrl600":"https://example.com/600x600bb.jpg"}]}
                """;

        assertEquals("https://example.com/600x600bb.jpg",
                ArtworkService.chooseArtworkUrl(response, "Believer", "Imagine Dragons"));
    }

    @Test
    void rejectsArtworkTooSmallToScaleClearly() {
        assertFalse(ArtworkService.isUsableResolution(299, 600));
        assertFalse(ArtworkService.isUsableResolution(600, 299));
        assertTrue(ArtworkService.isUsableResolution(300, 300));
    }
}
