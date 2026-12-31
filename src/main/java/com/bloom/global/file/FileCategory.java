package com.bloom.global.file;

import java.util.Map;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 업로드 용도별 S3 디렉토리와 허용 확장자(→ Content-Type). */
@RequiredArgsConstructor
public enum FileCategory {

    PROFILE_IMAGE("profiles", Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png", "webp", "image/webp")),
    MIDI("midi", Map.of("mid", "audio/midi", "midi", "audio/midi")),
    BACKING_TRACK("backing-tracks", Map.of("mp3", "audio/mpeg", "wav", "audio/wav"));

    @Getter
    private final String directory;
    private final Map<String, String> contentTypes;

    public Optional<String> findContentType(String extension) {
        return Optional.ofNullable(contentTypes.get(extension));
    }
}
