package edu.ai.kamalesh.demo.agents.openai

import edu.ai.kamalesh.demo.agents.Response

interface OpenAI {
    fun aiSearch(search: String): Response
}