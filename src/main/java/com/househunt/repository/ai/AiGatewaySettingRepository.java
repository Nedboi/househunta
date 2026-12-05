package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiGatewaySetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiGatewaySettingRepository extends JpaRepository<AiGatewaySetting, Long> {

    Optional<AiGatewaySetting> findBySettingKey(String settingKey);
}
