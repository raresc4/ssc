package ro.raresc4.ssc.dto;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RefreshRequestDto {
    private String refreshToken;
}
