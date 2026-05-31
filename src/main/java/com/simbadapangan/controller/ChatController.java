package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.ChatRequest;
import com.simbadapangan.dto.ChatResponse;
import com.simbadapangan.service.ChatbotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Chat Controller - Endpoint untuk Chatbot "Siska" SIMBADA PANGAN
 *
 * Base path class : /api/v1
 * POST /api/v1/chat → mengirim pesan ke chatbot
 * GET  /api/v1/chat/ping → tes koneksi controller
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ChatController {

    private final ChatbotService chatbotService;

    /**
     * POST /api/v1/chat
     * Menerima pesan dari user dan mengembalikan respons bot Siska
     */
    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatResponse>> sendMessage(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = chatbotService.processMessage(request.getMessage());
        return ResponseEntity.ok(ApiResponse.success("Pesan berhasil diproses", response));
    }

    /**
     * GET /api/v1/chat/ping
     * Endpoint tes sederhana untuk memastikan Controller terdaftar dengan benar
     */
    @GetMapping("/chat/ping")
    public ResponseEntity<ApiResponse<String>> ping() {
        return ResponseEntity.ok(ApiResponse.success("Chatbot Siska siap digunakan"));
    }
}
