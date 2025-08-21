package edu.ai.kamalesh.demo.config

import dev.langchain4j.model.openai.OpenAiChatModel
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
class LangChainConfig(

    @param:Value("\${spring.ai.openai.api-key}")
    private val apiKey: String,

    @param:Value("\${spring.ai.openai.chat.model}")
    private val modelName: String
) {

    @Bean
    fun chatModel(): OpenAiChatModel {
        return OpenAiChatModel.builder()
            .apiKey(apiKey)
            .modelName(modelName)
            .timeout(Duration.ofSeconds(60))
            .build()
    }

}
