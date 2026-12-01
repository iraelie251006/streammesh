package dev.iraelie.streaming_service.service;

import dev.iraelie.streaming_service.event.VideoEncodedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoEncodedEventConsumer {
    private final StringRedisTemplate redisTemplate;

    private static final String MASTER_PLAYLIST_KEY_PREFIX = "streaming:playlist:";

    @KafkaListener(
            topics = "video.encoded",
            groupId = "streaming-service-group"
    )
    public void consumeVideoEncodedEvent(VideoEncodedEvent event) {
        log.info("Consumed VideoEncodingEvent for movie: {} | success: {}",
                event.getMovieId(), event.isSuccess());

        if (event.isSuccess()) {
            String cacheKey = MASTER_PLAYLIST_KEY_PREFIX + event.getMovieId();

            redisTemplate.opsForValue().set(cacheKey, event.getMasterPlaylistKey());
            log.info("Master playlist key stored in Redis for movie: {}", event.getMovieId());
        } else {
            log.error("Encoding failed for movie: {} - {}", event.getMovieId(), event.getErrorMessage());
        }
    }
}
