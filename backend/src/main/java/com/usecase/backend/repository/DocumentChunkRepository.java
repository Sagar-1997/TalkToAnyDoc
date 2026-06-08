package com.usecase.backend.repository;

import com.usecase.backend.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findByDocumentIdOrderByChunkNumberAsc(Long documentId);

    @Query(value = """
            SELECT *
            FROM document_chunks
            WHERE document_id = :documentId
            ORDER BY embedding <=> CAST(:questionEmbedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<DocumentChunk> findRelevantChunksByEmbedding(
            @Param("documentId") Long documentId,
            @Param("questionEmbedding") String questionEmbedding,
            @Param("limit") int limit);

    @Modifying
    @Query(value = """
            UPDATE document_chunks
            SET embedding = CAST(:embedding AS vector)
            WHERE id = :chunkId
            """, nativeQuery = true)
    void updateEmbedding(
            @Param("chunkId") Long chunkId,
            @Param("embedding") String embedding);
}