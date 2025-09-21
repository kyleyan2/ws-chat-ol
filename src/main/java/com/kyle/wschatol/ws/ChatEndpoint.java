package com.kyle.wschatol.ws;

import com.alibaba.fastjson.JSON;
import com.kyle.wschatol.config.GetHttpSessionConfig;
import com.kyle.wschatol.entity.Message;
import com.kyle.wschatol.utils.MessageUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author 25385
 * @version 1.0
 * @since 2025/9/21
 * 管理 WS 通信
 */
@Slf4j
@Component
@ServerEndpoint(value = "/chat", configurator = GetHttpSessionConfig.class) // 该注解将被ServerEndpointExporter对象扫描用于将类标记为一个 WS 的端点，允许客户端通过 /chat 路径建立实时双向通信链接
public class ChatEndpoint {

    private static final Map<String, Session> ONLINE_USERS_MAP = new ConcurrentHashMap<>();

    private HttpSession httpSession;

    /**
     * 当有新的连接时调用
     *
     * @param session 当前会话
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig endpointConfig) {
        log.info("New connection: {}", session.getId());
        // 1.将session保存
        this.httpSession = (HttpSession) endpointConfig.getUserProperties().get(HttpSession.class.getName());
        String username = (String) this.httpSession.getAttribute("username"); // 一直到这里都是在想办法取用户名，实际情况可以使用ThreadLocal等其他更安全的工具
        ONLINE_USERS_MAP.put(username, session);
        // 2. 广播消息
        String message = MessageUtil.getMessage(true, null, ONLINE_USERS_MAP.keySet());
        broadcastAllUsers(message);
        log.info("广播完毕");
    }

    /**
     * 广播所有用户
     * @param message 消息
     */
    private void broadcastAllUsers(String message) {
        try {
            // 遍历mao获取到所有用户的session
            for (Map.Entry<String, Session> entry : ONLINE_USERS_MAP.entrySet()) {
                Session session = entry.getValue();
                session.getBasicRemote().sendText(message);
            }
        } catch (IOException e) {
            log.error("Error sending message: {}", e.getMessage());
        }
    }

    /**
     * 当有新的消息时调用
     * A ——> B
     *
     * @param message 消息
     */
    @OnMessage
    public void onMessage(String message) throws IOException {
        log.info("Received message: {}", message);
        Message wsMessage = JSON.parseObject(message, Message.class);
        String toUser = wsMessage.getToUser();
        String senMessage = wsMessage.getMessage();
        // 获取接收方的session
        Session session = ONLINE_USERS_MAP.getOrDefault(toUser, null);
        String username = (String) this.httpSession.getAttribute("username");
        session.getBasicRemote().sendText(MessageUtil.getMessage(false, username, senMessage));
    }

    /**
     * 当连接关闭时调用
     *
     * @param session 当前会话
     */
    @OnClose
    public void onClose(Session session) {
        // 移除当前用户session
        String username = (String) this.httpSession.getAttribute("username");
        ONLINE_USERS_MAP.remove(username);
        log.info("user:{} connection closed: {}", username, session.getId());
        // 通过其他用户，当前下线了
        String message = MessageUtil.getMessage(true, null, ONLINE_USERS_MAP.keySet());
        broadcastAllUsers(message);
    }

}
