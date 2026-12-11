package com.ct666ai.repository;

import com.ct666ai.dto.KnowledgeChunk;
import com.ct666ai.dto.KnowledgeDocument;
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


//        @Transactional
//        public void saveDocument(
//                String documentId,
//                String filename,
//                List<KnowledgeChunk> chunks) {
//
//
//
//            // TODO 1：保存文档基本信息
//            jdbcTemplate.update(
//                    "INSERT INTO knowledge_document " +
//                            "(document_id, filename, chunk_count) VALUES (?, ?, ?)",
//                    documentId,
//                    filename,
//                    chunks.size()
//            );
//
//            // TODO 2：遍历所有 KnowledgeChunk
//            for (KnowledgeChunk chunk : chunks) {
//                // ...
//                String vectorJson =
//                        objectMapper.writeValueAsString(chunk.vector());
//
//                chunk.chunk().index();
//                chunk.chunk().start();
//                chunk.chunk().end();
//                chunk.chunk().content();
//            }
//
//            // TODO 3：将 float[] 转换为 JSON
//
//            // TODO 4：保存每个 Chunk
//        }

    public void saveDocument(
            String documentId,
            String filename,
            long fileSize,
            String fileType,
            int chunkCount) {

        // TODO：使用 jdbcTemplate.update() 保存文档信息
        jdbcTemplate.update(
                "INSERT INTO knowledge_document\n" +
                        "(document_id, filename, file_size,\n" +
                        " file_type, status, chunk_count)\n" +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                documentId,
                filename,
                fileSize,
                fileType,
                "READY",
                chunkCount
        );


    }

    public List<KnowledgeDocument> findAll() {

        String sql = """
        SELECT document_id, filename, chunk_count
        FROM knowledge_document
        WHERE status = 'READY'
        ORDER BY created_at DESC
        """;

        // TODO：使用 jdbcTemplate.query() 查询
        return jdbcTemplate.query(sql,(rs,rowNum)->
                new KnowledgeDocument(
                    rs.getString("document_id"),
                    rs.getString("filename"),
                    rs.getInt("chunk_count")
                )
        );
    }

    }


