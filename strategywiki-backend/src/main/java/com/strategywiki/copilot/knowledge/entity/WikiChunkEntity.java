package com.strategywiki.copilot.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("wiki_chunk")
public class WikiChunkEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long documentId;

    private Integer chunkIndex;

    private String title;

    private String content;

    private Integer tokenCount;

    @TableField(exist = false)
    private String embeddingVector;

    private String metadataJson;

    private Boolean enabled;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
