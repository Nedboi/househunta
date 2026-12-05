package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AiSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiSettingRepository extends JpaRepository<AiSetting, Long> {
    Optional<AiSetting> findBySettingKey(String settingKey);
    default String getSettingValue(String key) {
        return findBySettingKey(key).map(AiSetting::getSettingValue).orElse(null);
    }
    default String getSettingValue(String key, String defaultValue) {
        return findBySettingKey(key).map(AiSetting::getSettingValue).orElse(defaultValue);
    }
}
