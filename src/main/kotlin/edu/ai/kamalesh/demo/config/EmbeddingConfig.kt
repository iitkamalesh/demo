package edu.ai.kamalesh.demo.config

import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.model.openai.OpenAiEmbeddingModel
import dev.langchain4j.model.openai.OpenAiEmbeddingModelName
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class EmbeddingConfig(
    @param:Value("\${spring.ai.openai.api-key}")
    private val apiKey: String,
) {

    @Bean
    fun embeddingModel(): EmbeddingModel {
        return OpenAiEmbeddingModel.builder()
            .apiKey(apiKey)
            .modelName(OpenAiEmbeddingModelName.TEXT_EMBEDDING_ADA_002)
            .build()
    }
}
