package com.strategywiki.copilot.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.strategywiki.copilot.knowledge.entity.WikiDocumentEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface WikiDocumentMapper extends BaseMapper<WikiDocumentEntity> {

    @Insert("""
            INSERT INTO wiki_document
                (title, category, version, source_type, source_url, content_hash, status, metadata_json, create_time, update_time)
            VALUES
                (#{entity.title}, #{entity.category}, #{entity.version}, #{entity.sourceType},
                 #{entity.sourceUrl}, #{entity.contentHash}, #{entity.status}, #{metadataJson}::jsonb,
                 #{entity.createTime}, #{entity.updateTime})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "entity.id")
    int insertBuiltinDocument(
            @Param("entity") WikiDocumentEntity entity,
            @Param("metadataJson") String metadataJson
    );

    @Update("""
            UPDATE wiki_document
            SET title = #{title},
                content_hash = #{contentHash},
                status = 'indexed',
                update_time = CURRENT_TIMESTAMP
            WHERE id = #{id}
            """)
    int markIndexed(
            @Param("id") Long id,
            @Param("title") String title,
            @Param("contentHash") String contentHash
    );
}
