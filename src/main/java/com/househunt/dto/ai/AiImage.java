package com.househunt.dto.ai;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiImage {

    private String type;
    private String url;
    private String detail;
    private byte[] data;
    private String mimeType;
}
