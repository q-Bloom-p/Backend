package com.bloom.global.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

class S3ServiceTest {

    private final S3Service s3Service = new S3Service(
            mock(S3Client.class), new AwsProperties("ap-northeast-2", "", "", new AwsProperties.S3("bucket")));

    @Test
    @DisplayName("업로드가 끝나면 파일 스트림을 닫는다")
    void closeStream() throws Exception {
        InputStream stream = spy(new ByteArrayInputStream(new byte[] {1}));
        MockMultipartFile file = new MockMultipartFile("file", "song.mid", null, new byte[] {1}) {
            @Override
            public InputStream getInputStream() {
                return stream;
            }
        };

        String key = s3Service.upload(file, FileCategory.MIDI);

        assertThat(key).startsWith("midi/").endsWith(".mid");
        verify(stream).close();
    }
}
