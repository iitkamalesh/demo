package edu.ai.kamalesh.demo.controllers

import org.springframework.ai.chat.model.ChatModel
import org.springframework.ai.chat.model.ChatResponse
import org.springframework.ai.chat.prompt.Prompt
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class AiController(@field:Autowired val chatModel: ChatModel) {

    @GetMapping("/ai")
    fun prompt(@RequestParam("prompt") prompt: Prompt): ChatResponse =
        chatModel.call(prompt)

    @GetMapping("/msg")
    fun ask(@RequestParam("msg") msg: String): String =
        chatModel.call(msg)

    @GetMapping("/")
    fun index(model: Model): String {
        model.addAttribute("message", "")
        model.addAttribute("response", "")
        return "chat"
    }

    @PostMapping("/ask")
    fun ask(@RequestParam message: String, model: Model): String {
        val response = chatModel.call(message)
        model.addAttribute("message", message)
        model.addAttribute("response", response)
        return "chat"
    }
}

