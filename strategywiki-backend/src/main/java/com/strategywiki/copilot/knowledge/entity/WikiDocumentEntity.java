package com.strategywiki.copilot.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("wiki_document")
public class WikiDocumentEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String category;

    private String version;

    private String sourceType;

    private String sourceUrl;

    private String contentHash;

    private String status;

    private String metadataJson;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
