package com.househunt.dto.whatsapp;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationPreferenceDto {
    private Boolean whatsappEnabled;
    private Boolean newMatch;
    private Boolean newEnquiry;
    private Boolean newMessage;
    private Boolean inspection;
    private Boolean propertyRecommendation;
    private Boolean accountSecurity;
}