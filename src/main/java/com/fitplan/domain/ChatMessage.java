package com.fitplan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** Satu pesan dalam percakapan dengan asisten. */
@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChatRole role;

    @Column(nullable = false, length = 2000)
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, columnDefinition = "varchar(30) not null default 'NONE'")
    private AssistantAction action = AssistantAction.NONE;

    @Column(name = "action_arg")
    private Integer actionArg;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean applied;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected ChatMessage() {
    }

    public ChatMessage(AppUser user, ChatRole role, String body, AssistantAction action, Integer actionArg) {
        this.user = user;
        this.role = role;
        this.body = body;
        this.action = action == null ? AssistantAction.NONE : action;
        this.actionArg = actionArg;
    }

    public Long getId() {
        return id;
    }

    public ChatRole getRole() {
        return role;
    }

    public String getBody() {
        return body;
    }

    public AssistantAction getAction() {
        return action;
    }

    public Integer getActionArg() {
        return actionArg;
    }

    public boolean isApplied() {
        return applied;
    }

    public void setApplied(boolean applied) {
        this.applied = applied;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isUser() {
        return role == ChatRole.USER;
    }

    public boolean isActionable() {
        return role == ChatRole.ASSISTANT && action != AssistantAction.NONE;
    }
}
