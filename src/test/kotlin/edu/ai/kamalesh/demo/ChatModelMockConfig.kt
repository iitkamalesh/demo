package edu.ai.kamalesh.demo

import org.springframework.ai.chat.messages.AssistantMessage
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.model.Generation
import org.springframework.ai.chat.prompt.Prompt

@Configuration
class ChatModelMockConfig {

    @Bean
    @Primary
    fun mockChatModel(): ChatModel {
        return ChatModel { prompt: Prompt ->
            val userInput = prompt.userMessages
                .joinToString(" ") { it.text }

            val assistantMessage = AssistantMessage("Mocked response to: $userInput")
            val generation = Generation(assistantMessage)

            return@ChatModel ChatResponse(listOf(generation))
        }
    }
}
