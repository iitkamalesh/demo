package edu.ai.kamalesh.demo.agents.github

import edu.ai.kamalesh.demo.agents.Response

interface GitHubPRTool {
    fun reviewPullRequest(prUrl: String): Response
    fun postComment(prUrl: String, comment: String): Response
}
