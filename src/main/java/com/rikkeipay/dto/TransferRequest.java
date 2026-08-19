package com.rikkeipay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record TransferRequest(
    String senderAccountId,

    @NotBlank(message = "Số tài khoản nhận không được để trống")
    String receiverAccountNumber,

    @NotBlank(message = "Mã ngân hàng không được để trống")
    @Pattern(regexp = "^(VCB|TCB|MB|ACB|BIDV)$", message = "Mã ngân hàng nhận không hợp lệ (ví dụ: VCB, TCB, MB)")
    String bankCode,

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "10000.0", inclusive = false, message = "Số tiền chuyển khoản phải lớn hơn 10000 VND")
    BigDecimal amount,

    String description
) {
}
