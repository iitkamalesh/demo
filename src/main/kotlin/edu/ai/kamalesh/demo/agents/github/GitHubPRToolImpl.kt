package edu.ai.kamalesh.demo.agents.github

import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.agents.gpt4all.Gpt4All
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import org.json.JSONArray
import org.json.JSONObject
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType

@Component
class GitHubPRToolImpl(
    @param:Value("\${GITHUB_TOKEN}")
    private val githubToken: String,
    private val gpt4All: Gpt4All,
) : GitHubPRTool {
    private val logger = logger()

    private val restTemplate = RestTemplate()

    @Tool(name = "GitHubPRToolPullRequest", value = ["Analyze a GitHub Pull Request and suggest line-specific review comments"])
    override fun reviewPullRequest(prUrl: String): Response {
        logger.info("GitHubPRToolPullRequest -> Processing request")
        try {
            val regex = """/([^/]+)/([^/]+)/pull/(\d+)""".toRegex()
            val match = regex.find(prUrl) ?: return Response("Invalid PR URL", Agents.GITHUB_REVIEW)
            val (owner, repo, prNumber) = match.destructured

            // Fetch PR details to get head SHA
            val prApiUrl = "https://api.github.com/repos/$owner/$repo/pulls/$prNumber"
            val headers = HttpHeaders().apply {
                set("Authorization", "token $githubToken")
                accept = listOf(MediaType.APPLICATION_JSON)
            }
            val prEntity = HttpEntity<String>(headers)
            val prResponse = restTemplate.exchange(prApiUrl, HttpMethod.GET, prEntity, String::class.java)
            val prJson = JSONObject(prResponse.body!!)
            val headSha = prJson.getJSONObject("head").getString("sha")

            // Fetch PR files with diff (patch)
            val filesApiUrl = "https://api.github.com/repos/$owner/$repo/pulls/$prNumber/files"
            val filesResponse = restTemplate.exchange(filesApiUrl, HttpMethod.GET, prEntity, String::class.java)
            val filesArray = JSONArray(filesResponse.body!!)

            val comments = mutableListOf<Triple<String, Int, String>>() // path, position, comment

            // For each file, analyze diff
            for (i in 0 until filesArray.length()) {
                val fileObj = filesArray.getJSONObject(i)
                val filename = fileObj.getString("filename")
                val patch = fileObj.optString("patch")

                if (patch.isNotEmpty()) {
                    val aiReview = generateAiReview(filename, patch)

                    // Map AI line numbers to patch positions
                    aiReview.forEach { (lineNumber, comment) ->
                        val position = mapLineToPosition(patch, lineNumber)
                        comments.add(Triple(filename, position, comment))
                    }
                }
            }

            // Post line-specific comments
            comments.forEach { (path, position, body) ->
                postLineComment(owner, repo, prNumber, path, position, headSha, body)
            }

            return Response("Posted ${comments.size} line-specific comments.", Agents.GITHUB_REVIEW)
        } catch (e: Exception) {
            return Response("Error: ${e.message}", Agents.GITHUB_REVIEW)
        }
    }

    private fun generateAiReview(filename: String, patch: String): List<Pair<Int, String>> {
        val prompt = """
        You are a code reviewer AI.
        Analyze the following diff for file: $filename
        
        Diff:
        $patch

        Instructions:
        - Suggest improvements, optimizations, or bug fixes.
        - Only mention actual code changes.
        - Format each suggestion as: "<snippet> : <comment>"
        - Do NOT include line numbers; we will map them automatically.
    """.trimIndent()

        val aiResponse = gpt4All.aiSearch(prompt).message

        val comments = mutableListOf<Pair<Int, String>>()
        val patchLines = patch.split("\n")
        var newFileLine = 0

        for ((_, line) in patchLines.withIndex()) {
            if (line.startsWith("@@")) {
                // extract new file starting line
                val match = "@@ -(\\d+),(\\d+) \\+(\\d+),(\\d+) @@".toRegex().find(line)
                newFileLine = match?.groupValues?.get(3)?.toInt() ?: newFileLine
            } else if (line.startsWith("+") && !line.startsWith("+++")) {
                val content = line.drop(1)
                // if AI suggests this snippet, map comment to newFileLine
                if (aiResponse.contains(content)) {
                    comments.add(newFileLine to "AI Suggestion: check '$content'")
                }
                newFileLine++
            } else if (!line.startsWith("-")) {
                newFileLine++
            }
        }

        return comments
    }


    private fun mapLineToPosition(patch: String, targetLine: Int): Int {
        val lines = patch.split("\n")
        var position = 0
        var newFileLine = 0
        for (line in lines) {
            if (line.startsWith("@@")) {
                val match = "@@ -(\\d+),(\\d+) \\+(\\d+),(\\d+) @@".toRegex().find(line)
                if (match != null) {
                    newFileLine = match.groupValues[3].toInt() - 1
                }
            } else if (!line.startsWith("-")) {
                newFileLine++
            }
            position++
            if (newFileLine == targetLine) {
                return position
            }
        }
        return position
    }

    private fun postLineComment(
        owner: String,
        repo: String,
        prNumber: String,
        path: String,
        position: Int,
        commitSha: String,
        body: String
    ) {
        val apiUrl = "https://api.github.com/repos/$owner/$repo/pulls/$prNumber/comments"
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
            set("Authorization", "token $githubToken")
        }

        val jsonBody = JSONObject().apply {
            put("body", body)
            put("commit_id", commitSha)
            put("path", path)
            put("position", position)
        }

        val entity = HttpEntity(jsonBody.toString(), headers)
        restTemplate.postForEntity(apiUrl, entity, String::class.java)
    }

    @Tool(name = "GitHubPRToolComment", value = ["Post a generic comment to a GitHub PR"])
    override fun postComment(prUrl: String, comment: String): Response {
        logger.info("GitHubPRToolComment -> posting comments")
        val regex = """/([^/]+)/([^/]+)/pull/(\d+)""".toRegex()
        val match = regex.find(prUrl) ?: return Response("Invalid PR URL", Agents.GITHUB_REVIEW)
        val (owner, repo, prNumber) = match.destructured

        val apiUrl = "https://api.github.com/repos/$owner/$repo/issues/$prNumber/comments"
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
            set("Authorization", "token $githubToken")
        }
        val bodyJson = JSONObject().apply { put("body", comment) }
        val entity = HttpEntity(bodyJson.toString(), headers)

        restTemplate.postForEntity(apiUrl, entity, String::class.java)
        return Response("Comment posted: $comment", Agents.GITHUB_REVIEW)
    }
}
