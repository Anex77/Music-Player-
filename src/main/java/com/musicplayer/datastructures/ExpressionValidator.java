package com.musicplayer.datastructures;

public class ExpressionValidator {

    public boolean hasBalancedDelimiters(String expression) {
        if (expression == null) {
            return false;
        }

        DelimiterNode top = null;

        // Opening delimiters are pushed; each closing delimiter must match the stack top.
        for (int index = 0; index < expression.length(); index++) {
            char current = expression.charAt(index);

            if (isOpeningDelimiter(current)) {
                top = new DelimiterNode(current, top);
            } else if (isClosingDelimiter(current)) {
                if (top == null || !matches(top.value, current)) {
                    return false;
                }
                top = top.next;
            }
        }

        return top == null;
    }

    private boolean isOpeningDelimiter(char value) {
        return value == '(' || value == '[' || value == '{';
    }

    private boolean isClosingDelimiter(char value) {
        return value == ')' || value == ']' || value == '}';
    }

    private boolean matches(char opening, char closing) {
        return (opening == '(' && closing == ')')
                || (opening == '[' && closing == ']')
                || (opening == '{' && closing == '}');
    }

    private static class DelimiterNode {
        private final char value;
        private final DelimiterNode next;

        private DelimiterNode(char value, DelimiterNode next) {
            this.value = value;
            this.next = next;
        }
    }
}