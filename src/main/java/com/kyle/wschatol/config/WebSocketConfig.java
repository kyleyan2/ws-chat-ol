package com.kyle.wschatol.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * @author 25385
 * @version 1.0
 * @since 2025/9/21
 */
@Configuration
public class WebSocketConfig {

    /**
     * 创建一个 ServerEndpointExporter 对象，用于扫描 @ServerEndpoint 注解
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

}
