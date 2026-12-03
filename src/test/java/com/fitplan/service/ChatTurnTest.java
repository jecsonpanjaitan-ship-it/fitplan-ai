package com.fitplan.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatTurnTest {

    @Test
    void dropsLeadingAssistantTurns() {
        List<ChatTurn> r = ChatTurn.normalize(List.of(new ChatTurn("assistant", "halo"), new ChatTurn("user", "hai")));
        assertEquals(1, r.size());
        assertEquals("user", r.get(0).role());
    }

    @Test
    void mergesConsecutiveSameRole() {
        List<ChatTurn> r = ChatTurn.normalize(List.of(new ChatTurn("user", "a"), new ChatTurn("user", "b"), new ChatTurn("assistant", "c")));
        assertEquals(2, r.size());
        assertEquals("a\nb", r.get(0).content());
    }

    @Test
    void skipsBlankContent() {
        assertEquals(0, ChatTurn.normalize(List.of(new ChatTurn("user", "  "))).size());
    }
}
