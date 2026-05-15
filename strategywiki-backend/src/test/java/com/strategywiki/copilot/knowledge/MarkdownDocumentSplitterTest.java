package com.strategywiki.copilot.knowledge;

import static org.assertj.core.api.Assertions.assertThat;

import com.strategywiki.copilot.common.properties.RagProperties;
import com.strategywiki.copilot.knowledge.model.DocumentChunkDraft;
import java.util.List;
import org.junit.jupiter.api.Test;

class MarkdownDocumentSplitterTest {

    @Test
    void splitKeepsChunksWithinConfiguredSize() {
        MarkdownDocumentSplitter splitter = new MarkdownDocumentSplitter(
                new RagProperties(80, 80, 4000, 5, 4, 1200, 1536)
        );

        String content = """
                # 德国科技胜利攻略

                第一段用于说明德国前期应该快速扩张，并且尽快规划学院和工业区。

                第二段用于说明山脉可以帮助学院获得更好的相邻加成，工业区则提供生产力。

                第三段用于说明如果邻居威胁较高，需要保留远程单位和城墙节奏。
                """;

        List<DocumentChunkDraft> chunks = splitter.split("德国科技胜利攻略", content);

        assertThat(chunks).hasSizeGreaterThan(1);
        assertThat(chunks).allSatisfy(chunk -> {
            assertThat(chunk.content()).hasSizeLessThanOrEqualTo(80);
            assertThat(chunk.title()).isEqualTo("德国科技胜利攻略");
            assertThat(chunk.tokenCount()).isPositive();
        });
    }

    @Test
    void splitLongParagraphWithOverlap() {
        MarkdownDocumentSplitter splitter = new MarkdownDocumentSplitter(
                new RagProperties(50, 50, 4000, 5, 4, 1200, 1536)
        );

        String content = "山脉".repeat(60);

        List<DocumentChunkDraft> chunks = splitter.split("学院相邻加成", content);

        assertThat(chunks).hasSizeGreaterThan(2);
        assertThat(chunks).allSatisfy(chunk -> assertThat(chunk.content()).hasSizeLessThanOrEqualTo(50));
    }
}
