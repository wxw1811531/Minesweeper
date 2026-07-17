package com.minesweeper;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private JTextField userField;
    private boolean confirmed = false;

    public LoginDialog(Frame owner, String initial) {
        super(owner, "登录", true);
        setLayout(new BorderLayout());
        JPanel p = new JPanel(new FlowLayout());
        p.add(new JLabel("用户名："));
        userField = new JTextField(initial, 20);
        p.add(userField);
        add(p, BorderLayout.CENTER);
        JPanel btns = new JPanel();
        JButton ok = new JButton("确定");
        JButton cancel = new JButton("取消");
        btns.add(ok); btns.add(cancel);
        add(btns, BorderLayout.SOUTH);
        ok.addActionListener(e -> { confirmed = true; setVisible(false); });
        cancel.addActionListener(e -> { confirmed = false; setVisible(false);});
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isConfirmed(){return confirmed;}
    public String getUserName(){return userField.getText().trim();}
}
