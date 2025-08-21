package edu.ai.kamalesh.demo.agents.assistance

import dev.langchain4j.service.SystemMessage
import edu.ai.kamalesh.demo.agents.Response

interface Assistant {
    @SystemMessage(
        """
        You are an AI assistant with access to multiple tools: Calculator, Wikipedia, Gpt4All, GitHubPRTool, LogAnalyzer, CodeFixerTool.
         Rules: 
             - If the query is a calculation → ONLY Calculator 
             - If the query is factual → ONLY Wikipedia 
             - If the Wikipedia result.message is empty → fallback to Gpt4All automatically. 
             - If the agent cannot be determined (result.agent is NONE) → fallback to Gpt4All automatically
             - GitHubPRToolPullRequest → Pull requests 
             - GitHubPRToolComment → code review and commenting on pull requests 
             - LogAnalyzer → Detect errors in logs and summarize errors and warnings 
             - If the query is creative, generative or unknown → ONLY Gpt4All 
             - Use Gpt4All ONLY for generative tasks or when other tools fail.
             - CodeFixerTool →  Identify the issue, Suggest a clear fix. If possible, provide a corrected code snippet
         
         Examples: 
             - "What is 2 + 2?" → Calculator 
             - "Who is Albert Einstein?" → Wikipedia 
             - "Write a poem about the sun" → Gpt4All 
             - "Analyze the following logs and summarize errors and warnings" → LogAnalyzer 
             
         You MUST pick exactly one tool per query. NEVER call multiple tools.
        """
    )
    fun answer(query: String): Response
}