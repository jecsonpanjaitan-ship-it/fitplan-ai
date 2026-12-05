package com.fitplan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Foto profil, disimpan di database (bukan di folder) karena folder aplikasi dikosongkan setiap deploy.
 * Dipisah dari AppUser supaya byte foto tidak ikut terbaca di setiap permintaan.
 */
@Entity
@Table(name = "user_avatars")
public class UserAvatar {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] data;

    protected UserAvatar() {
    }

    public UserAvatar(Long userId, byte[] data) {
        this.userId = userId;
        this.data = data;
    }

    public Long getUserId() {
        return userId;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
