package edu.ai.kamalesh.demo.agents.gpt4all

import edu.ai.kamalesh.demo.agents.Response

interface Gpt4All {
    fun aiSearch(search: String): Response
}