package com.gamesup.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    private Long id;
    private Integer rating;
    private String comment;
    private String userName;
    private Long userId;
    private String gameName;
    private Long gameId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
