package com.fitplan.service;

import com.fitplan.domain.CheckInStatus;
import com.fitplan.domain.Feeling;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CheckInForm {

    @NotNull(message = "Pilih status latihanmu.")
    private CheckInStatus status = CheckInStatus.DONE;

    @Min(value = 0, message = "Durasi tidak boleh negatif.")
    @Max(value = 300, message = "Durasi maksimal 300 menit.")
    private Integer minutes;

    private Feeling feeling;

    @Size(max = 500, message = "Catatan maksimal 500 karakter.")
    private String note;

    public CheckInStatus getStatus() {
        return status;
    }

    public void setStatus(CheckInStatus status) {
        this.status = status;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public void setMinutes(Integer minutes) {
        this.minutes = minutes;
    }

    public Feeling getFeeling() {
        return feeling;
    }

    public void setFeeling(Feeling feeling) {
        this.feeling = feeling;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
