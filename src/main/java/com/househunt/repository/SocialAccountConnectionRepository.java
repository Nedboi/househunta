package com.househunt.repository;

import com.househunt.model.entity.SocialAccountConnection;
import com.househunt.model.enums.SocialPlatform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocialAccountConnectionRepository extends JpaRepository<SocialAccountConnection, Long> {

    List<SocialAccountConnection> findByProvider(SocialPlatform provider);

    Optional<SocialAccountConnection> findByProviderAndExternalAccountId(SocialPlatform provider, String externalAccountId);
}