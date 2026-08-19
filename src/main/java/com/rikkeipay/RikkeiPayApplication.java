package com.rikkeipay;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RikkeiPayApplication {

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPayApplication.class, args);
    }

    @Bean
    public CommandLineRunner verifyToolRegistration(ApplicationContext ctx) {
        return args -> {
            System.out.println("\n==========================================================");
            System.out.println(" KIỂM TRA ĐĂNG KÝ AI TOOL (SPRING BEAN FUNCTION)");
            System.out.println("==========================================================");
            
            boolean containsTool = ctx.containsBean("bankTransferTool");
            
            if (containsTool) {
                System.out.println("[SUCCESS] Đã tìm thấy Bean 'bankTransferTool' được đăng ký trong Spring Context!");
                System.out.println("[INFO] Thông tin lớp triển khai: " + ctx.getBean("bankTransferTool").getClass().getName());
            } else {
                System.out.println("[ERROR] Không tìm thấy Bean 'bankTransferTool'. Vui lòng kiểm tra lại cấu hình BankTransferToolConfig.");
            }
            System.out.println("==========================================================\n");
        };
    }
}
