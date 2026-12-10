package com.ct666ai.repository;

import com.ct666ai.dto.KnowledgeChunk;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;


@Repository
    public class KnowledgeRepository {

        private final JdbcTemplate jdbcTemplate;
        private final ObjectMapper objectMapper;

        public KnowledgeRepository(
                JdbcTemplate jdbcTemplate,
                ObjectMapper objectMapper) {

            this.jdbcTemplate = jdbcTemplate;
            this.objectMapper = objectMapper;
        }


        @Transactional
        public void saveDocument(
                String documentId,
                String filename,
                List<KnowledgeChunk> chunks) {



            // TODO 1：保存文档基本信息
            jdbcTemplate.update(
                    "INSERT INTO knowledge_document " +
                            "(document_id, filename, chunk_count) VALUES (?, ?, ?)",
                    documentId,
                    filename,
                    chunks.size()
            );

            // TODO 2：遍历所有 KnowledgeChunk
            for (KnowledgeChunk chunk : chunks) {
                // ...
                String vectorJson =
                        objectMapper.writeValueAsString(chunk.vector());

                chunk.chunk().index();
                chunk.chunk().start();
                chunk.chunk().end();
                chunk.chunk().content();
            }

            // TODO 3：将 float[] 转换为 JSON

            // TODO 4：保存每个 Chunk
        }

    }


