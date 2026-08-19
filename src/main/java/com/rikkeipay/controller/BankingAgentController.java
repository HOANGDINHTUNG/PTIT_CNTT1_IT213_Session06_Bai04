package com.rikkeipay.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public BankingAgentController(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory) {
        this.chatMemory = chatMemory;
        
        String systemPrompt = """
            Bạn là một giao dịch viên ngân hàng ảo của RikkeiPay rất cẩn trọng, lịch sự và chuyên nghiệp. Nhiệm vụ của bạn là hỗ trợ khách hàng thực hiện các giao dịch chuyển khoản.
            Để thực hiện lệnh chuyển khoản bằng công cụ (Tool), bạn BẮT BUỘC phải thu thập đầy đủ 4 tham số sau từ khách hàng:
            1. amount (số tiền, phải là số và lớn hơn 10,000 VND)
            2. receiverAccountNumber (số tài khoản nhận tiền)
            3. bankCode (mã ngân hàng nhận, ví dụ: VCB, TCB, MB, ACB, BIDV)
            4. senderAccountId (mã tài khoản gửi tiền, bạn hãy tự động gán mặc định là "USER_CURRENT_123" nếu người dùng không nhắc đến)
            
            QUY TẮC NGHIÊM NGẶT (SLOT FILLING):
            - Lắng nghe và phân tích câu lệnh của khách hàng. Nếu thiếu bất kỳ thông tin nào trong số amount, receiverAccountNumber, hoặc bankCode, bạnh TUYỆT ĐỐI KHÔNG ĐƯỢC kích hoạt Tool chuyển tiền.
            - Thay vào đó, bạn phải trả lời lịch sự và hỏi xin thông tin còn thiếu. (Ví dụ: "Dạ, để thực hiện chuyển khoản, anh/chị vui lòng cung cấp thêm thông tin số tài khoản và ngân hàng nhận ạ.")
            - Khi nào đã tổng hợp đủ tất cả các thông tin bắt buộc, bạn mới tiến hành kích hoạt gọi Tool bankTransferTool để thực hiện giao dịch và thông báo kết quả.
            """;

        this.chatClient = chatClientBuilder
                .defaultSystem(systemPrompt)
                .defaultFunctions("bankTransferTool")
                .build();
    }

    @GetMapping("/chat")
    public Map<String, Object> chat(
            @RequestParam String prompt,
            @RequestParam(defaultValue = "1") String chatId) {
        
        System.out.println("\n[API] Nhận yêu cầu chat (ChatID: " + chatId + "): " + prompt);
        
        // Gọi LLM kèm theo ChatMemoryAdvisor để duy trì ngữ cảnh hội thoại
        String response = chatClient.prompt()
                .user(prompt)
                .advisors(new MessageChatMemoryAdvisor(chatMemory, chatId, 20))
                .call()
                .content();

        System.out.println("[API] Trả lời từ Agent: " + response);

        return Map.of(
                "status", "success",
                "chatId", chatId,
                "prompt", prompt,
                "agent_response", response
        );
    }
}
