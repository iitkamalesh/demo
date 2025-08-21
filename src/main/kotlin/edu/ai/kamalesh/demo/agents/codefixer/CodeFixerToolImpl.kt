package edu.ai.kamalesh.demo.agents.codefixer

import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.stereotype.Component
import com.hexadevlabs.gpt4all.LLModel
import edu.ai.kamalesh.demo.codeindexing.CodeIndexingTool
import edu.ai.kamalesh.demo.utils.splitMessageAndCode

@Component
class CodeFixerToolImpl(
    private val model: LLModel,
    private val codeIndexingTool: CodeIndexingTool  // <-- inject indexing tool
) : CodeFixerTool {

    private val logger = logger()

    @Tool(
        name = "CodeFixer",
        value = ["Given logs, propose a fix using relevant code from the indexed codebase."]
    )
    override fun proposeFix(logs: String, relatedCode: String): Response {
        logger.info("Proposing fix using indexed code...")

        // Use semantic search to get relevant code snippets
        val relevantCode = codeIndexingTool.searchRelevantCode(logs, topK = 5)

        val prompt = """
            Logs:
            $logs

            Relevant code from project:
            $relevantCode

            Suggest a fix in Kotlin. Provide only the code block if possible.
        """.trimIndent()

        val rawOutput = model.generate(prompt, LLModel.config().build())
        val (message, code) = splitMessageAndCode(rawOutput)

        return Response(message = message, code = code, agent = Agents.CODE_FIXER)
    }
}

