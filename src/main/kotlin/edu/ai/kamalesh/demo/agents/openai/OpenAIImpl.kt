package edu.ai.kamalesh.demo.agents.openai

import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.ai.chat.model.ChatModel
import org.springframework.stereotype.Component

@Component
class OpenAIImpl(private val chatModel: ChatModel): OpenAI {
    private val logger = logger()

    @Tool("Text generation (summaries, brainstorming, explanations). Not for facts found on wikipedia. Not for math")
    override fun aiSearch(search: String): Response {
        logger.info("Searching using Generative AI. Prompt:\n$search")

        return try {
            val resultMessage = chatModel.call(search)
            logger.info("Generative AI response:\n$resultMessage")
            Response(resultMessage, Agents.GENERATIVE_AI)
        } catch (e: Exception) {
            logger.error("Error calling Generative AI: ${e.message}", e)
            Response("Error from Generative AI: ${e.message}", Agents.GENERATIVE_AI)
        }
    }
}
