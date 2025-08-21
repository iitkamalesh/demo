package edu.ai.kamalesh.demo.agents.gpt4all

import com.hexadevlabs.gpt4all.LLModel
import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.utils.logger
import edu.ai.kamalesh.demo.utils.splitMessageAndCode
import org.springframework.stereotype.Component

@Component
class GPT4AllImpl(private val model: LLModel): Gpt4All  {
    private val logger = logger()

    @Tool(
        name = "Gpt4All",
        value = ["Text generation (summaries, brainstorming, explanations). Not for facts found on wikipedia. Not for math"],
    )
    override fun aiSearch(search: String): Response {
        logger.info("Searching using LLM")
        val config = LLModel.config().build()
        val raw = model.generate(search, config)
        val (message, code) = splitMessageAndCode(raw)
        return Response(message = message, code = code, agent = Agents.GENERATIVE_AI)
    }

}
