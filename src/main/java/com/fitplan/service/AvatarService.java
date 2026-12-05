package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.UserAvatar;
import com.fitplan.repo.UserAvatarRepository;
import com.fitplan.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AvatarService {

    private final UserAvatarRepository avatars;
    private final UserRepository users;

    public AvatarService(UserAvatarRepository avatars, UserRepository users) {
        this.avatars = avatars;
        this.users = users;
    }

    /** @throws IllegalArgumentException jika file bukan gambar yang valid atau terlalu besar */
    @Transactional
    public void save(AppUser user, byte[] raw) {
        byte[] jpeg = AvatarProcessor.toSquareJpeg(raw);
        UserAvatar avatar = avatars.findById(user.getId()).orElse(null);
        if (avatar == null) {
            avatar = new UserAvatar(user.getId(), jpeg);
        } else {
            avatar.setData(jpeg);
        }
        avatars.save(avatar);
        users.findById(user.getId()).orElseThrow().setAvatarVersion(System.currentTimeMillis());
    }

    @Transactional
    public void remove(AppUser user) {
        avatars.deleteById(user.getId());
        users.findById(user.getId()).orElseThrow().setAvatarVersion(0);
    }

    @Transactional(readOnly = true)
    public Optional<byte[]> find(Long userId) {
        return avatars.findById(userId).map(UserAvatar::getData);
    }
}
