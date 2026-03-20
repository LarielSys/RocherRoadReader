package com.daka.rocher.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignedUrlDTO {
    private String url;
    private Long expires;
}
