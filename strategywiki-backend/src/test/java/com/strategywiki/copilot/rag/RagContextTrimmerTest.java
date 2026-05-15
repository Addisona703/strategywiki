package com.strategywiki.copilot.rag;

import static org.assertj.core.api.Assertions.assertThat;

import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.rag.model.RetrievedChunk;
import java.util.List;
import org.junit.jupiter.api.Test;

class RagContextTrimmerTest {

    @Test
    void trimLimitsSingleChunkAndTotalContextLength() {
        RagContextTrimmer trimmer = new RagContextTrimmer(
                new RagProperties(5, 30, 65, 5, 4, 1200, 1536)
        );
        List<RetrievedChunk> chunks = List.of(
                chunk(1, "a".repeat(50)),
                chunk(2, "b".repeat(30)),
                chunk(3, "c".repeat(30))
        );

        List<RetrievedChunk> trimmed = trimmer.trim(chunks);

        assertThat(trimmed).hasSize(2);
        assertThat(trimmed.getFirst().content()).hasSize(30);
        assertThat(trimmed.get(1).content()).hasSize(30);
    }

    private RetrievedChunk chunk(long id, String content) {
        return new RetrievedChunk(
                id,
                10L,
                "测试文档",
                "classpath:documents/test.md",
                (int) id,
                "测试",
                content,
                0.9
        );
    }
}
