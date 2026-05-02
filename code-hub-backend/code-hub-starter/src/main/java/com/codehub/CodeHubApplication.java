package com.codehub;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Code Hub 开发者社区平台 - 启动类
 *
 * @author Code Hub Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.codehub.mapper")
public class CodeHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeHubApplication.class, args);
        System.out.println("""
            
            ╔═══════════════════════════════════════════════════════════╗
            ║                                                           ║
            ║   ███████╗██╗     ███████╗███╗   ███╗███████╗              ║
            ║   ██╔════╝██║     ██╔════╝████╗ ████║██╔════╝              ║
            ║   ███████╗██║     █████╗  ██╔████╔██║███████╗              ║
            ║   ╚════██║██║     ██╔══╝  ██║╚██╔╝██║╚════██║              ║
            ║   ███████║███████╗███████╗██║ ╚═╝ ██║███████║              ║
            ║   ╚══════╝╚══════╝╚══════╝╚═╝     ╚═╝╚══════╝              ║
            ║                                                           ║
            ║   🚀 Code Hub Backend Started Successfully!               ║
            ║   📚 API Docs: http://localhost:8080/api/doc.html        ║
            ║   📖 Knife4j: http://localhost:8080/api/doc.html          ║
            ║                                                           ║
            ╚═══════════════════════════════════════════════════════════╝
            """);
    }
}
