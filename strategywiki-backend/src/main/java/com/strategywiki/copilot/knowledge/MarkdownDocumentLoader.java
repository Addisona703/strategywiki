package com.strategywiki.copilot.knowledge;

import com.strategywiki.copilot.common.properties.KnowledgeProperties;
import com.strategywiki.copilot.knowledge.model.KnowledgeDocument;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class MarkdownDocumentLoader {

    private final KnowledgeProperties properties;
    private final ResourcePatternResolver resourcePatternResolver;

    public MarkdownDocumentLoader(KnowledgeProperties properties, ResourcePatternResolver resourcePatternResolver) {
        this.properties = properties;
        this.resourcePatternResolver = resourcePatternResolver;
    }

    public List<KnowledgeDocument> loadDocuments() {
        try {
            Resource[] resources = resourcePatternResolver.getResources(properties.documentsLocation());
            return List.of(resources).stream()
                    .filter(Resource::isReadable)
                    .filter(resource -> resource.getFilename() != null && resource.getFilename().endsWith(".md"))
                    .map(this::toDocument)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load markdown documents", ex);
        }
    }

    private KnowledgeDocument toDocument(Resource resource) {
        try {
            String content = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String title = extractTitle(content, resource.getFilename());
            String sourceUrl = "classpath:documents/" + resource.getFilename();
            return new KnowledgeDocument(title, content, sourceUrl, sha256(content));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read markdown document: " + resource.getFilename(), ex);
        }
    }

    private String extractTitle(String content, String filename) {
        return content.lines()
                .map(String::trim)
                .filter(line -> line.startsWith("# "))
                .map(line -> line.substring(2).trim())
                .filter(title -> !title.isBlank())
                .findFirst()
                .orElse(filename == null ? "Untitled Document" : filename.replace(".md", ""));
    }

    private String sha256(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
