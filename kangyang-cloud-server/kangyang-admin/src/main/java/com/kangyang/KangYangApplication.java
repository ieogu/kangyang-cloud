package com.kangyang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 启动程序
 * 
 * @author kangyang
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class KangYangApplication
{
    /** 启动横幅：KANGYANG 大字（figlet standard 字体） */
    private static final String LOGO = " _  __      _      _   _    ____  __   __     _      _   _    ____\n" +
            "| |/ /     / \\    | \\ | |  / ___| \\ \\ / /    / \\    | \\ | |  / ___|\n" +
            "| ' /     / _ \\   |  \\| | | |  _   \\ V /    / _ \\   |  \\| | | |  _\n" +
            "| . \\    / ___ \\  | |\\  | | |_| |   | |    / ___ \\  | |\\  | | |_| |\n" +
            "|_|\\_\\  /_/   \\_\\ |_| \\_|  \\____|   |_|   /_/   \\_\\ |_| \\_|  \\____|";

    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        ConfigurableApplicationContext context = SpringApplication.run(KangYangApplication.class, args);
        String port = context.getEnvironment().getProperty("server.port", "8080");
        String appVersion = context.getEnvironment().getProperty("kangyang.version", "");
        String bootVersion = SpringBootVersion.getVersion();

        System.out.println("\n" + LOGO);
        System.out.println("\n                 康养云管理系统  ·  KangYang Cloud");
        System.out.println("        Application " + appVersion + "  |  Spring Boot " + bootVersion);
        System.out.println("\n(♥◠‿◠)ﾉﾞ  康养云启动成功   ლ(´ڡ`ლ)ﾞ");
        System.out.println("--------------------------------------------------");
        System.out.println("  服务地址 : http://localhost:" + port);
        System.out.println("  接口文档 : http://localhost:" + port + "/swagger-ui.html");
        System.out.println("--------------------------------------------------");
    }
}
