package com.strategywiki.copilot.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.strategywiki.copilot.ai.ChatModelClient;
import com.strategywiki.copilot.ai.EmbeddingModelClient;
import com.strategywiki.copilot.ai.model.ChatResult;
import com.strategywiki.copilot.ai.model.EmbeddingResult;
import com.strategywiki.copilot.chat.ChatService;
import com.strategywiki.copilot.chat.dto.ChatRequest;
import com.strategywiki.copilot.chat.dto.ChatResponse;
import com.strategywiki.copilot.knowledge.KnowledgeIngestionService;
import com.strategywiki.copilot.knowledge.model.IngestionResult;
import com.strategywiki.copilot.rag.RagRetriever;
import com.strategywiki.copilot.rag.model.RagSearchResponse;
import com.strategywiki.copilot.situation.SituationAnalysisService;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeRequest;
import com.strategywiki.copilot.situation.dto.SituationAnalyzeResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@Tag("integration")
@SpringBootTest(properties = "strategywiki.ai.dashscope.api-key=integration-test")
@ActiveProfiles("integration")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@EnabledIfEnvironmentVariable(named = "STRATEGYWIKI_RUN_INTEGRATION_TESTS", matches = "true")
class BackendIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private KnowledgeIngestionService ingestionService;

    @Autowired
    private RagRetriever ragRetriever;

    @Autowired
    private ChatService chatService;

    @Autowired
    private SituationAnalysisService situationAnalysisService;

    @MockBean
    private EmbeddingModelClient embeddingModelClient;

    @MockBean
    private ChatModelClient chatModelClient;

    @BeforeEach
    void setUpModels() {
        when(embeddingModelClient.embed(anyString()))
                .thenAnswer(invocation -> new EmbeddingResult(vectorFor(invocation.getArgument(0)), "test", "stable-embedding"));
        when(chatModelClient.generate(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ChatResult(
                        "集成测试回答：根据检索内容和规则，优先处理学院、产能和防御节奏。",
                        "test",
                        "stable-chat",
                        120,
                        36
                ));
    }

    @Test
    @Order(1)
    void flywayAppliesSchemaAndSeedData() {
        String wikiDocumentTable = jdbcTemplate.queryForObject("SELECT to_regclass('public.wiki_document')", String.class);
        String retrievalLogTable = jdbcTemplate.queryForObject("SELECT to_regclass('public.retrieval_log')", String.class);
        Integer seededRuleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM strategy_rule", Integer.class);
        Integer seededDocumentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM wiki_document", Integer.class);

        assertThat(wikiDocumentTable).isEqualTo("wiki_document");
        assertThat(retrievalLogTable).isEqualTo("retrieval_log");
        assertThat(seededRuleCount).isGreaterThanOrEqualTo(1);
        assertThat(seededDocumentCount).isGreaterThanOrEqualTo(5);
    }

    @Test
    @Order(2)
    void ingestsBuiltinDocumentsAndRetrievesChunks() {
        IngestionResult result = ingestionService.ingestBuiltinDocuments();

        assertThat(result.documentCount()).isGreaterThanOrEqualTo(5);
        assertThat(result.chunkCount()).isGreaterThan(0);

        RagSearchResponse response = ragRetriever.search("山脉 学院 科技胜利");

        assertThat(response.chunks()).isNotEmpty();
        assertThat(response.sources()).isNotEmpty();
        assertThat(response.context()).contains("山脉");
    }

    @Test
    @Order(3)
    void chatPersistsAnswerAndRetrievalLog() {
        ingestionService.ingestBuiltinDocuments();

        ChatResponse response = chatService.chat(new ChatRequest(null, "山脉对学院有什么帮助？"));
        Integer logCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM retrieval_log WHERE message_id = ?",
                Integer.class,
                response.messageId()
        );

        assertThat(response.sessionId()).isNotBlank();
        assertThat(response.messageId()).isNotNull();
        assertThat(response.answer()).contains("集成测试回答");
        assertThat(response.sources()).isNotEmpty();
        assertThat(logCount).isEqualTo(1);
    }

    @Test
    @Order(4)
    void situationAnalysisMatchesRulesSourcesAndRetrievalLog() {
        ingestionService.ingestBuiltinDocuments();

        SituationAnalyzeResponse response = situationAnalysisService.analyze(new SituationAnalyzeRequest(
                "文明6",
                "德国",
                "科技胜利",
                45,
                4,
                List.of("山脉", "丘陵"),
                "阿兹特克",
                "高",
                "德国，科技胜利，45 回合，4 城，山脉和丘陵，邻居阿兹特克，威胁高。"
        ));
        Integer logCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM retrieval_log WHERE message_id = ?",
                Integer.class,
                response.messageId()
        );

        assertThat(response.summary()).contains("德国", "科技胜利");
        assertThat(response.answer()).contains("集成测试回答");
        assertThat(response.matchedRules()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(response.sources()).isNotEmpty();
        assertThat(logCount).isEqualTo(1);
    }

    private static List<Double> vectorFor(String text) {
        byte[] digest = sha256(text);
        List<Double> vector = new ArrayList<>(1024);
        for (int index = 0; index < 1024; index++) {
            int value = digest[index % digest.length] & 0xff;
            vector.add((value + 1) / 256.0);
        }
        return vector;
    }

    private static byte[] sha256(String text) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is required by the JDK", ex);
        }
    }
}
