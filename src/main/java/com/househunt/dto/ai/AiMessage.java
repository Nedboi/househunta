package com.househunt.dto.ai;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiMessage {

    @Builder.Default
    private Role role = Role.user;

    private String content;

    @Builder.Default
    private List<AiImage> images = new ArrayList<>();

    public enum Role {
        system, user, assistant, tool
    }
}
