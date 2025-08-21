package edu.ai.kamalesh.demo.codeindexing

import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.data.embedding.Embedding
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.File
import kotlin.math.sqrt

@Component
class CodeIndexingToolImpl(
    private val embeddingModel: EmbeddingModel,
    @param:Value("\${root-dir}") private val rootDir: String
) : CodeIndexingTool {

    private val logger = logger()
    private val storedEmbeddings = mutableListOf<Pair<Embedding, String>>()

    override fun indexCodebase(extensions: List<String>) {
        File(rootDir).walkTopDown()
            .filter { it.isFile && extensions.any { ext -> it.name.endsWith(".$ext") } }
            .forEach { file ->
                val content = file.readText()
                val embedding = embeddingModel.embed(content).content()
                storedEmbeddings.add(embedding to content)
                logger.info("Indexed file: ${file.absolutePath}")
            }
    }

    override fun searchRelevantCode(query: String, topK: Int): String {
        val queryVector = embeddingModel.embed(query).content().vector()
        return storedEmbeddings
            .map { (embedding, content) -> content to cosineSimilarity(queryVector, embedding.vector()) }
            .sortedByDescending { it.second }
            .take(topK)
            .joinToString("\n\n---\n\n") { it.first }
    }

    private fun cosineSimilarity(vec1: FloatArray, vec2: FloatArray): Double {
        var dot = 0.0
        var normA = 0.0
        var normB = 0.0
        for (i in vec1.indices) {
            dot += vec1[i] * vec2[i]
            normA += vec1[i] * vec1[i]
            normB += vec2[i] * vec2[i]
        }
        return dot / (sqrt(normA) * sqrt(normB))
    }
}
