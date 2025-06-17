package PROG_Part_2;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * ChatMenu provides the main interface for the QuickChat application.
 * It allows users to send messages, view recent messages, and exit the application.
 */
public class ChatMenu extends JFrame {
    private JButton btnSendMessages;
    private JButton btnShowRecent;
    private JButton btnExit;
    private JLabel lblWelcome;
    private MessageStorage messageStorage;
    
    /**
     * Constructor for the ChatMenu
     */
    public ChatMenu() {
        initComponents();
        // Initialize message storage for handling messages
        messageStorage = new MessageStorage();
    }
     
    /**
     * Initializes the UI components
     */
    private void initComponents() {
        // Setup the frame
        setTitle("QuickChat Menu");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create components
        lblWelcome = new JLabel("Welcome to QuickChat");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        
        btnSendMessages = new JButton("Send Messages");
        btnShowRecent = new JButton("Show Recent Messages");
        btnExit = new JButton("Exit");
        
        // Set layout
        setLayout(new BorderLayout());
        add(lblWelcome, BorderLayout.NORTH);
        
        // Add buttons to a panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(3, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        buttonPanel.add(btnSendMessages);
        buttonPanel.add(btnShowRecent);
        buttonPanel.add(btnExit);
        
        add(buttonPanel, BorderLayout.CENTER);
        
        // Add action listeners
        btnSendMessages.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSendMessages();
            }
        });
        
        btnShowRecent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showMessageReportMenu();
            } 
        });
        
        btnExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        // This will show a message to the user when they click close (X)
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                JOptionPane.showMessageDialog(null, "Please use the 'Quit' button to exit the app.");
            }
        });
    }
    
    /**
     * Handles the process of sending messages
     */
    private void handleSendMessages() {
        // Ask how many messages the user wants to send
        int numMessages = getNumberOfMessages();
        if (numMessages <= 0) return;
        
        // Process each message
        int messagesSent = 0;
        int currentMessageNumber = messageStorage.getNextMessageNumber();
        
        for (int i = 0; i < numMessages; i++) {
            // Get recipient information
            Recipient recipient = getRecipientDetails(i+1, numMessages);
            if (recipient == null) {
                if (skipMessageConfirmation("recipient entry")) {
                    continue;
                }
                i--; // Retry this message
                continue;
            }
            
            // Get message content
            String content = getMessageContent(i+1, numMessages);
            if (content == null) {
                if (skipMessageConfirmation("message content entry")) {
                    continue;
                }
                i--; // Retry this message
                continue;
            }
            
            // Validate content length
            if (content.length() > 250) {
                JOptionPane.showMessageDialog(this, 
                    "Message content exceeds 250 characters. Please shorten your message.",
                    "Message Too Long",
                    JOptionPane.ERROR_MESSAGE);
                i--;
                continue;
            }
            
            // Create and process message
            Message message = new Message(currentMessageNumber++, recipient.toString(), content);
            messagesSent += processMessage(message);
        }
        
        // Final summary
        showSummary(messagesSent);
    }

    // Helper Methods
    private int getNumberOfMessages() {
        String input = JOptionPane.showInputDialog(this, 
                "How many messages would you like to send?", 
                "Number of Messages", 
                JOptionPane.QUESTION_MESSAGE);
        
        if (input == null) return -1; // User canceled
        
        try {
            int num = Integer.parseInt(input);
            if (num <= 0) {
                showError("Please enter a positive number.");
                return -1;
            }
            return num;
        } catch (NumberFormatException e) {
            showError("Please enter a valid number.");
            return -1;
        }
    }

    private Recipient getRecipientDetails(int current, int total) {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        
        panel.add(new JLabel("Message " + current + " of " + total));
        panel.add(new JLabel("Recipient Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Phone Number (with country code):"));
        panel.add(phoneField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
                "Recipient Details", JOptionPane.OK_CANCEL_OPTION);
        
        if (result != JOptionPane.OK_OPTION) return null;
        
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        
        if (name.isEmpty() || phone.isEmpty()) {
            showError("Both name and phone number are required.");
            return null;
        }
        
        if (!isValidPhoneNumber(phone)) {
            showError("Phone number is incorrectly formatted. Please include country code (e.g., +1234567890)");
            return null;
        }
        
        return new Recipient(name, phone);
    }

    private boolean isValidPhoneNumber(String phone) {
        // Basic international phone number validation
        return phone.matches("^\\+[0-9]{10,15}$");
    }

    private String getMessageContent(int current, int total) {
        return JOptionPane.showInputDialog(this, 
                "Message " + current + " of " + total + "\nEnter message content (max 250 chars):", 
                "Message Content", 
                JOptionPane.QUESTION_MESSAGE);
    }

    private boolean skipMessageConfirmation(String action) {
        int choice = JOptionPane.showConfirmDialog(this, 
                "Skip this " + action + "?", 
                "Skip Confirmation", 
                JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }

    private int processMessage(Message message) {
        String[] options = {"Send", "Store", "Discard"};
        int choice = JOptionPane.showOptionDialog(this, 
                message.toString() + "\n\nWhat would you like to do with this message?", 
                "Message Created", 
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                options, 
                options[0]);
        
        switch (choice) {
            case 0: // Send
            case 1: // Store
                messageStorage.addMessage(message);
                messageStorage.saveMessages();
                JOptionPane.showMessageDialog(this, 
                        choice == 0 ? "Message sent successfully!" : "Message stored for later sending.", 
                        choice == 0 ? "Message Sent" : "Message Stored", 
                        JOptionPane.INFORMATION_MESSAGE);
                return 1;
            default: // Discard or closed dialog
                JOptionPane.showMessageDialog(this, 
                        "Message discarded.", 
                        "Message Discarded", 
                        JOptionPane.INFORMATION_MESSAGE);
                return 0;
        }
    }

    private void showSummary(int messagesSent) {
        if (messagesSent > 0) {
            JOptionPane.showMessageDialog(this, 
                    "You have sent/stored " + messagesSent + " message(s).", 
                    "Message Summary", 
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, 
                message, 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
    }

   
     private void showMessageReportMenu() {
      new MessageReportMenu(messageStorage);
}
     
    // Recipient class to hold name and phone number
    private static class Recipient {
        private final String name;
        private final String phoneNumber;
        
        public Recipient(String name, String phoneNumber) {
            this.name = name;
            this.phoneNumber = phoneNumber;
        }
        
        @Override
        public String toString() {
            return name + " (" + phoneNumber + ")";
        }
    }

    /**
     * Main method for testing the ChatMenu independently
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ChatMenu().setVisible(true);
            }
        });
    }
}
class MessageReportMenu {
    private MessageStorage messageStorage;

    public MessageReportMenu(MessageStorage messageStorage) {
        this.messageStorage = messageStorage;
        createReportMenu();
    }

    private void createReportMenu() {
        JFrame reportFrame = new JFrame("Message Report Center");
        reportFrame.setSize(600, 500);
        reportFrame.setLocationRelativeTo(null);
        reportFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel reportPanel = new JPanel();
        reportPanel.setLayout(new BoxLayout(reportPanel, BoxLayout.Y_AXIS));
        reportPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("MESSAGE REPORT CENTER");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        reportPanel.add(titleLabel);

        JButton storedMessagesButton = new JButton("Stored Messages Operations");
        storedMessagesButton.addActionListener(e -> showStoredMessagesMenu());
        storedMessagesButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        reportPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        reportPanel.add(storedMessagesButton);
        
        reportFrame.add(reportPanel);
        reportFrame.setVisible(true);
    }

    private void showStoredMessagesMenu() {
        JFrame frame = new JFrame("Stored Messages Operations");
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton longestMessageButton = new JButton("Display Longest Message");
        longestMessageButton.addActionListener(e -> showLongestMessage());
        
        JButton searchByIdButton = new JButton("Search by Message ID");
        searchByIdButton.addActionListener(e -> searchMessageById());
        
        JButton searchByRecipientButton = new JButton("Search by Recipient");
        searchByRecipientButton.addActionListener(e -> searchMessagesByRecipient());
        
        JButton deleteByHashButton = new JButton("Delete by Message Hash");
        deleteByHashButton.addActionListener(e -> deleteMessageByHash());
        
        JButton fullReportButton = new JButton("Display Full Report");
        fullReportButton.addActionListener(e -> displayFullReport());

        panel.add(longestMessageButton);
        panel.add(searchByIdButton);
        panel.add(searchByRecipientButton);
        panel.add(deleteByHashButton);
        panel.add(fullReportButton);
        
        frame.add(panel);
        frame.setVisible(true);
    }

    private void showLongestMessage() {
        if (messageStorage.getMessages().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages available.");
            return;
        }

        Message longestMsg = messageStorage.getMessages().get(0);
        for (Message msg : messageStorage.getMessages()) {
            if (msg.getContent().length() > longestMsg.getContent().length()) {
                longestMsg = msg;
            }
        }

        showMessageDetails("Longest Message", longestMsg);
    }

    private void searchMessageById() {
        String id = JOptionPane.showInputDialog("Enter Message ID:");
        if (id == null || id.trim().isEmpty()) return;

        for (Message msg : messageStorage.getMessages()) {
            if (msg.getMessageId().equalsIgnoreCase(id.trim())) {
                showMessageDetails("Message Found", msg);
                return;
            }
        }

        JOptionPane.showMessageDialog(null, "Message with ID '" + id + "' not found.");
    }

    private void searchMessagesByRecipient() {
        String recipient = JOptionPane.showInputDialog("Enter Recipient:");
        if (recipient == null || recipient.trim().isEmpty()) return;

        StringBuilder sb = new StringBuilder();
        sb.append("=== Messages for ").append(recipient).append(" ===\n\n");
        
        boolean found = false;
        for (Message msg : messageStorage.getMessages()) {
            if (msg.getRecipient().equalsIgnoreCase(recipient.trim())) {
                sb.append("ID: ").append(msg.getMessageId()).append("\n");
                sb.append("Number: ").append(msg.getMessageNumber()).append("\n");
                sb.append("Content: ").append(msg.getContent()).append("\n");
                sb.append("Length: ").append(msg.getContent().length()).append(" chars\n\n");
                found = true;
            }
        }

        if (!found) {
            JOptionPane.showMessageDialog(null, "No messages found for recipient '" + recipient + "'.");
            return;
        }

        showTextInFrame("Messages for " + recipient, sb.toString());
    }

    private void deleteMessageByHash() {
        String hash = JOptionPane.showInputDialog("Enter Message Hash to Delete:");
        if (hash == null || hash.trim().isEmpty()) return;

        boolean removed = messageStorage.getMessages().removeIf(
            msg -> msg.getContentHash().equalsIgnoreCase(hash.trim())
        );

        if (removed) {
            messageStorage.saveMessages();
            JOptionPane.showMessageDialog(null, "Message deleted successfully.");
        } else {
            JOptionPane.showMessageDialog(null, "Message with hash '" + hash + "' not found.");
        }
    }

    private void displayFullReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FULL MESSAGE REPORT ===\n\n");
        sb.append("Total Messages: ").append(messageStorage.getMessages().size()).append("\n\n");

        for (Message msg : messageStorage.getMessages()) {
            sb.append("ID: ").append(msg.getMessageId()).append("\n");
            sb.append("Number: ").append(msg.getMessageNumber()).append("\n");
            sb.append("Recipient: ").append(msg.getRecipient()).append("\n");
            sb.append("Content: ").append(msg.getContent()).append("\n");
            sb.append("Length: ").append(msg.getContent().length()).append(" chars\n\n");
        }

        showTextInFrame("Full Message Report", sb.toString());
    }

    private void showMessageDetails(String title, Message message) {
        String details = "ID: " + message.getMessageId() + "\n" +
                        "Number: " + message.getMessageNumber() + "\n" +
                        "Recipient: " + message.getRecipient() + "\n" +
                        "Content: " + message.getContent() + "\n" +
                        "Length: " + message.getContent().length() + " characters";
        
        showTextInFrame(title, details);
    }

    private void showTextInFrame(String title, String text) {
        JFrame frame = new JFrame(title);
        frame.setSize(500, 400);
        frame.setLocationRelativeTo(null);
        
        JTextArea textArea = new JTextArea(text);
        textArea.setEditable(false);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        
        frame.add(new JScrollPane(textArea));
        frame.setVisible(true);
    }
}