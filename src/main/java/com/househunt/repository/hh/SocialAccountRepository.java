package com.househunt.repository.hh;

import com.househunt.model.entity.hh.SocialAccount;
import com.househunt.model.enums.hh.SocialPlatform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    List<SocialAccount> findByIsActiveTrue();
    List<SocialAccount> findByPlatformAndIsActiveTrue(SocialPlatform platform);
}
