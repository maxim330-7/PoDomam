package io.github.maxim.security;

import io.github.maxim.entity.Dialog;
import io.github.maxim.enums.ListingStatusType;
import io.github.maxim.repository.DialogRepository;
import io.github.maxim.repository.BlockedUserRepository;
import io.github.maxim.repository.ListingImageRepository;
import io.github.maxim.repository.ListingRepository;
import io.github.maxim.repository.MessageRepository;
import io.github.maxim.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.NoSuchElementException;

@Component("authorization")
@Transactional(readOnly = true)
public class AuthorizationService {
    private final UserRepository users;
    private final ListingRepository listings;
    private final ListingImageRepository images;
    private final DialogRepository dialogs;
    private final MessageRepository messages;
    private final BlockedUserRepository blocks;

    public AuthorizationService(UserRepository users, ListingRepository listings,
                                ListingImageRepository images, DialogRepository dialogs,
                                MessageRepository messages, BlockedUserRepository blocks) {
        this.users = users;
        this.listings = listings;
        this.images = images;
        this.dialogs = dialogs;
        this.messages = messages;
        this.blocks = blocks;
    }
    
}
