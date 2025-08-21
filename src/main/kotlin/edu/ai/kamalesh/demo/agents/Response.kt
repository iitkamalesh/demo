package edu.ai.kamalesh.demo.agents

data class Response(val message: String, val agent: Agents, val code: String? = null)

enum class Agents(val value: String){
    CALCULATOR("Calculator"),
    WIKIPEDIA("Wikipedia"),
    GENERATIVE_AI("GenerativeAI"),
    NONE("None"),
    GITHUB_REVIEW("GithubReview"),
    LOG_ANALYZER("LogAnalyzer"),
    CODE_FIXER("CodeFixer")
}
