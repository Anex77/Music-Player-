package com.musicplayer.datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpressionValidatorTest {

    private final ExpressionValidator validator = new ExpressionValidator();

    @Test
    void acceptsBalancedNestedDelimiters() {
        assertTrue(validator.hasBalancedDelimiters("a * (b + [c - {d}])"));
    }

    @Test
    void rejectsMismatchedDelimiters() {
        assertFalse(validator.hasBalancedDelimiters("([)]"));
    }

    @Test
    void rejectsUnclosedOpeningDelimiter() {
        assertFalse(validator.hasBalancedDelimiters("(a + b"));
    }

    @Test
    void rejectsUnexpectedClosingDelimiter() {
        assertFalse(validator.hasBalancedDelimiters("a + b)"));
    }

    @Test
    void acceptsExpressionWithoutDelimiters() {
        assertTrue(validator.hasBalancedDelimiters("songId + duration"));
    }

    @Test
    void acceptsEmptyInputAndRejectsNull() {
        assertTrue(validator.hasBalancedDelimiters(""));
        assertFalse(validator.hasBalancedDelimiters(null));
    }
}