package com.example.launcher;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.URI;
import java.awt.Desktop;

class Launcher extends JFrame {
    private JTextArea logArea = new JTextArea(20, 80);
    private JProgressBar progressBar = new JProgressBar(0, 4);

    public Launcher() {
        initUI();
    }

    private void initUI() {
        setTitle("全栈智能启动器 v2025.3");
        setLayout(new BorderLayout(10, 10));

        // 控制面板
        JPanel controlPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        StyledButton startBtn = new StyledButton("🚀 启动系统", new Color(67, 160, 71));
        StyledButton stopBtn = new StyledButton("🛑 紧急停止", new Color(229, 57, 53));

        // 事件绑定
        startBtn.addActionListener(e -> startSystem());
        stopBtn.addActionListener(e -> stopSystem());

        // 组装界面
        controlPanel.add(startBtn);
        controlPanel.add(stopBtn);
        add(controlPanel, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(progressBar, BorderLayout.SOUTH);

        // 窗口设置
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));
    }

    // 自定义按钮样式
    class StyledButton extends JButton {
        public StyledButton(String text, Color bg) {
            super(text);
            setBackground(bg);
            setForeground(Color.WHITE);
            setFont(new Font("微软雅黑", Font.BOLD, 14));
            setBorder(BorderFactory.createEmptyBorder(10,  25, 10, 25));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    // 启动系统逻辑
    private void startSystem() {
        updateProgress(1, "启动系统...");

        // 启动后端和前端
        startBackend();
        startFrontend();

        // 打开浏览器
        openBrowser("http://localhost:8080");

        updateProgress(4, "系统已启动！");
    }

    private void startBackend() {
        updateProgress(2, "启动后端服务...");
        appendLog("启动后端服务...");
        // 这里省略命令行启动逻辑，直接使用 IDEA 运行后端服务
    }

    private void startFrontend() {
        updateProgress(3, "启动前端应用...");
        appendLog("启动前端应用...");
        // 这里省略命令行启动逻辑，直接使用 IDEA 运行前端应用
    }

    // 浏览器启动
    private void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                String[] cmd = System.getProperty("os.name").contains("Windows") ?
                        new String[]{"rundll32", "url.dll,FileProtocolHandler", url} :
                        new String[]{"xdg-open", url};
                Runtime.getRuntime().exec(cmd);
            }
        } catch (Exception e) {
            appendLog("浏览器启动失败: " + e.getMessage());
        }
    }

    // 更新进度条
    private void updateProgress(int step, String message) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(step);
            progressBar.setString(message);
            logArea.append("\n▶  " + message + "\n");
        });
    }

    // 输出日志
    private void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(text + "\n");
        });
    }

    // 停止系统
    private void stopSystem() {
        updateProgress(0, "系统已停止");
        appendLog("系统已停止");
        // 这里只是模拟停止操作，你可以根据需要实际停止进程
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Launcher().setVisible(true));
    }
}
