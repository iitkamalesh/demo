package edu.ai.kamalesh.demo.controllers

import dev.langchain4j.model.chat.ChatModel
import dev.langchain4j.service.AiServices
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.agents.assistance.Assistant
import edu.ai.kamalesh.demo.agents.calculator.CalculatorTool
import edu.ai.kamalesh.demo.agents.codefixer.CodeFixerTool
import edu.ai.kamalesh.demo.agents.github.GitHubPRTool
import edu.ai.kamalesh.demo.agents.gpt4all.Gpt4All
import edu.ai.kamalesh.demo.agents.loganalyzer.LogAnalyzer
import edu.ai.kamalesh.demo.agents.wikipedia.WikipediaTool
import edu.ai.kamalesh.demo.utils.logger
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class AgenticController(
    // Best practice: use constructor injection instead of @Autowired
    private val chatModel: ChatModel,
    private val calculatorTool: CalculatorTool,
    private val wikipediaTool: WikipediaTool,
    private val gpt4All: Gpt4All,
    private val gitHubPRTool: GitHubPRTool,
    private val logAnalyzer: LogAnalyzer,
    private val codeFixerTool: CodeFixerTool,
) {

    private val logger = logger()

    @GetMapping("/agent")
    fun index(model: Model): String {
        model.addAttribute("message", "")
        model.addAttribute("response", Response(agent = Agents.NONE, message = ""))
        return "agent"
    }

    /**
     * This method is now a suspend function, which allows Spring to handle
     * the asynchronous execution on a non-blocking thread without using runBlocking.
     * This is the recommended approach for modern Spring web applications.
     */
    @PostMapping("/agent")
    suspend fun index(@RequestParam message: String, model: Model): String {
        // Build the agent once per request
        val agent = AiServices.builder(Assistant::class.java)
            .chatModel(chatModel)
            .tools(
                calculatorTool,
                gpt4All,
                wikipediaTool,
                gitHubPRTool,
                logAnalyzer,
                codeFixerTool,
            )
            .build()

        // Use coroutineScope to manage the structured concurrency
        val response = coroutineScope {
            // Launch the primary agent call asynchronously
            val agenticResponseDeferred = async { agent.answer(message) }

            // If the primary agent's response is a fallback scenario,
            // launch the GPT fallback search.
            // This is a cleaner way to handle the conditional fallback
            val fallbackResponse = try {
                val agenticResponse = agenticResponseDeferred.await()
                if (agenticResponse.agent == Agents.NONE || (agenticResponse.agent == Agents.WIKIPEDIA && agenticResponse.message.isEmpty())) {
                    logger.info("Falling back to Generative AI...")
                    gpt4All.aiSearch(message)
                } else {
                    agenticResponse
                }
            } catch (e: Exception) {
                // In case of an error with the main agent, fall back to GPT
                logger.error("Agentic call failed, falling back to Generative AI", e)
                gpt4All.aiSearch(message)
            }
            fallbackResponse
        }

        model.addAttribute("message", message)
        model.addAttribute("response", response)
        return "agent"
    }
}
