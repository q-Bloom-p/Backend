package com.bloom.global.file;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;
    private final AwsProperties awsProperties;

    /** 파일을 업로드하고 S3 key를 반환합니다. */
    public String upload(MultipartFile file, FileCategory category) {
        if (file.isEmpty()) {
            throw new FileException(FileErrorCode.EMPTY_FILE);
        }
        String extension = extractExtension(file.getOriginalFilename());
        String contentType = category.findContentType(extension)
                .orElseThrow(() -> new FileException(FileErrorCode.UNSUPPORTED_EXTENSION));
        String key = "%s/%s.%s".formatted(category.getDirectory(), UUID.randomUUID(), extension);

        try (InputStream inputStream = file.getInputStream()) {
            s3Client.putObject(
                    request -> request.bucket(awsProperties.s3().bucket()).key(key).contentType(contentType),
                    RequestBody.fromInputStream(inputStream, file.getSize()));
        } catch (IOException | SdkException e) {
            throw new FileException(FileErrorCode.STORAGE_FAILED, e);
        }
        return key;
    }

    public void delete(String key) {
        try {
            s3Client.deleteObject(request -> request.bucket(awsProperties.s3().bucket()).key(key));
        } catch (SdkException e) {
            throw new FileException(FileErrorCode.STORAGE_FAILED, e);
        }
    }

    private String extractExtension(String filename) {
        String extension = StringUtils.getFilenameExtension(filename);
        return extension == null ? "" : extension.toLowerCase(Locale.ROOT);
    }
}
