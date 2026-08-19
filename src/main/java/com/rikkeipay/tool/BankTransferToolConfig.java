package com.rikkeipay.tool;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;

@Configuration
public class BankTransferToolConfig {

    private static final BigDecimal FIXED_MOCK_BALANCE = new BigDecimal("5000000"); // 5,000,000 VND

    /**
     * Khai báo Function Bean đóng vai trò là công cụ chuyển khoản (bankTransferTool).
     * @Description cung cấp metadata quan trọng cho LLM biết khi nào cần gọi tool này.
     */
    @Bean
    @Description("Hàm này thực hiện lệnh chuyển khoản bằng cách nhận yêu cầu TransferRequest (bao gồm tài khoản nhận, mã ngân hàng nhận và số tiền) và trả về TransferResponse kết quả giao dịch. Hàm tự động kiểm tra số dư và tiến hành chuyển khoản nếu hợp lệ.")
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            
            System.out.println("\n[SYSTEM] Tiến hành xử lý giao dịch chuyển khoản cho người dùng: " + request.senderAccountId());
            System.out.println("[SYSTEM] Yêu cầu chuyển " + request.amount() + " VND đến tài khoản " + request.receiverAccountNumber() + " (Ngân hàng: " + request.bankCode() + ")");

            // Giả lập logic của Core Banking
            if (FIXED_MOCK_BALANCE.compareTo(request.amount()) >= 0) {
                // Thành công
                String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                System.out.println("[SYSTEM] Trạng thái: SUCCESS. Mã GD: " + txnId);
                return new TransferResponse(txnId, TransferResponse.STATUS_SUCCESS, "Giao dịch thành công. Đã chuyển tiền.");
            } else {
                // Thất bại
                System.out.println("[SYSTEM] Trạng thái: FAILED. Lý do: Số dư tài khoản không đủ.");
                return new TransferResponse(null, TransferResponse.STATUS_FAILED, "Số dư tài khoản không đủ để thực hiện giao dịch.");
            }
        };
    }
}
