package com.fitplan.domain;

/** Tindakan yang bisa diterapkan pengguna dari jawaban asisten. */
public enum AssistantAction {
    NONE(""),
    SET_MINUTES("Terapkan ke rencana"),
    GO_VEGETARIAN("Terapkan ke menu"),
    BUILD_SHOPPING("Buat daftar belanja"),
    REGENERATE_MEALS("Susun ulang menu"),
    REGENERATE_PLAN("Susun ulang rencana");

    private final String buttonLabel;

    AssistantAction(String buttonLabel) {
        this.buttonLabel = buttonLabel;
    }

    public String getButtonLabel() {
        return buttonLabel;
    }
}