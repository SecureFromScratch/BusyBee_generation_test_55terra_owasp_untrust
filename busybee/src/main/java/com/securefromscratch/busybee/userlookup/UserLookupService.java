package com.securefromscratch.busybee.userlookup;

import java.util.List;

import org.owasp.untrust.vv.SingleLine;
import org.springframework.stereotype.Service;

@Service
public class UserLookupService {
    private final UserLookupRepository userLookupRepository;

    public UserLookupService(UserLookupRepository userLookupRepository) {
        this.userLookupRepository = userLookupRepository;
    }

    public List<UserLookupResponse> lookup(SingleLine query) {
        return userLookupRepository.findUsernamesContaining(query.exposeUnchecked()).stream()
                .map(UserLookupResponse::new)
                .toList();
    }
}
