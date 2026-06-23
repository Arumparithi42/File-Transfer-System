package GUI;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import DataBase.PeerStorage;

import java.util.List;

public class MainDashboard extends JFrame {
    private JPanel contentPanel;
    private JButton homeBtn, p2pBtn, settingsBtn;
    private Color primaryColor = new Color(41, 128, 185);
    private Color sidebarColor = new Color(44, 62, 80);
    private Color hoverColor = new Color(52, 73, 94);
    private Color backgroundColor = new Color(236, 240, 241);
    private Color activeButtonColor = new Color(52, 152, 219);
    private PeerStorage peerStorage = new PeerStorage();
    private DefaultListModel<String> serverListModel;
    private JList<String> serverList;
    
    private static final int ICON_SIZE = 24;
    
    private String currentUser = "Guest";
    
    public MainDashboard() {
        setTitle("P2P File Transfer System");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Initialize discovery list model early
        serverListModel = new DefaultListModel<>();
        serverList = new JList<>(serverListModel);

        // Create Header
        createHeader();

        // Create Sidebar
        createSidebar();

        // Create Content Area
        createContentArea();

        setVisible(true);

        // start discovery for the UI (only once)
        Network.IntegrationFacade.startDiscovery();
        // setup periodic refresh of discovered servers
        javax.swing.Timer t = new javax.swing.Timer(1000, e -> refreshDiscoveredServers());
        t.setRepeats(true);
        t.start();
    }
    
    private void createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(getWidth(), 70));
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(189, 195, 199)),
            new EmptyBorder(15, 25, 15, 25)
        ));
        
        JLabel appName = new JLabel("P2P File Transfer");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        appName.setForeground(primaryColor);
        
        header.add(appName, BorderLayout.WEST);
        
        add(header, BorderLayout.NORTH);
    }
    
    private void createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(sidebarColor);
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setLayout(new BorderLayout());
        
        // Top Section - Navigation
        JPanel navPanel = new JPanel();
        navPanel.setBackground(sidebarColor);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(new EmptyBorder(30, 0, 0, 0));
        
        // Navigation Buttons (removed clientServerBtn)
        homeBtn = createSidebarButton("  Home", "home.png", true);
        p2pBtn = createSidebarButton("  P2P Transfer", "transfer.png", false);
        
        navPanel.add(homeBtn);
        navPanel.add(Box.createVerticalStrut(10));
        navPanel.add(p2pBtn);
        
        // Bottom Section - Settings
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(sidebarColor);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(new EmptyBorder(0, 0, 30, 0));
        
        settingsBtn = createSidebarButton("  Settings", "settings.png", false);
        bottomPanel.add(settingsBtn);
        
        sidebar.add(navPanel, BorderLayout.NORTH);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        
        add(sidebar, BorderLayout.WEST);
    }
    
    private JButton createSidebarButton(String text, String iconFileName, boolean active) {
        ImageIcon icon = loadIcon(iconFileName);
        JButton btn = new JButton(text, icon);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(active ? activeButtonColor : sidebarColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(250, 50));
        btn.setPreferredSize(new Dimension(250, 50));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 30, 10, 20));
        btn.setIconTextGap(10);
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.getBackground() != activeButtonColor) {
                    btn.setBackground(hoverColor);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.getBackground() != activeButtonColor) {
                    btn.setBackground(sidebarColor);
                }
            }
        });
        
        btn.addActionListener(e -> {
            setActiveButton(btn);
            updateContentArea(text);
        });
        
        return btn;
    }
    
    private ImageIcon loadIcon(String fileName) {
        try {
            File iconFile = new File(fileName);
            if (!iconFile.exists()) {
                iconFile = new File("src/GUI/" + fileName);
            }
            
            if (iconFile.exists()) {
                BufferedImage img = ImageIO.read(iconFile);
                Image scaledImg = img.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            } else {
                System.out.println("Icon not found: " + fileName);
                return null;
            }
        } catch (Exception e) {
            System.out.println("Error loading icon: " + fileName);
            e.printStackTrace();
            return null;
        }
    }
    
    private void setActiveButton(JButton activeBtn) {
        JButton[] buttons = {homeBtn, p2pBtn, settingsBtn};
        for (JButton btn : buttons) {
            if (btn == activeBtn) {
                btn.setBackground(activeButtonColor);
            } else {
                btn.setBackground(sidebarColor);
            }
        }
    }
    
    private void createContentArea() {
        contentPanel = new JPanel();
        contentPanel.setBackground(backgroundColor);
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        
        showHomePage();
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private void showHomePage() {
        contentPanel.removeAll();
        
        JPanel homePanel = new JPanel();
        homePanel.setBackground(backgroundColor);
        homePanel.setLayout(new BoxLayout(homePanel, BoxLayout.Y_AXIS));
        
        JLabel welcomeLabel = new JLabel("Welcome to P2P File Transfer System");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(new Color(44, 62, 80));
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        homePanel.add(welcomeLabel);
        homePanel.add(Box.createVerticalStrut(20));
        
        JTextArea description = new JTextArea(
            "A secure and efficient peer-to-peer file transfer application.\n\n" +
            "Features:\n" +
            "• Direct P2P file sharing with no intermediary servers\n" +
            "• Automatic peer discovery on local network\n" +
            "• Fast and reliable file transfers\n" +
            "• User-friendly interface\n\n" +
            "Click 'P2P Transfer' from the sidebar to get started."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        description.setForeground(new Color(52, 73, 94));
        description.setBackground(backgroundColor);
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        homePanel.add(description);
        homePanel.add(Box.createVerticalStrut(40));
        
        JPanel quickActionsPanel = createQuickActionsPanel();
        quickActionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        homePanel.add(quickActionsPanel);
        
        contentPanel.add(homePanel, BorderLayout.NORTH);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        panel.setBackground(backgroundColor);
        
        JButton startP2PBtn = createActionButton("Start P2P Transfer");
        startP2PBtn.addActionListener(e -> {
            setActiveButton(p2pBtn);
            showP2PPage();
        });
        
        panel.add(startP2PBtn);
        
        return panel;
    }
    
    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(primaryColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 45));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(31, 97, 141));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(primaryColor);
            }
        });
        
        return btn;
    }
    
    private void updateContentArea(String buttonText) {
        if (buttonText.contains("Home")) {
            showHomePage();
        } else if (buttonText.contains("P2P")) {
            showP2PPage();
        } else if (buttonText.contains("Settings")) {
            showSettingsPage();
        }
    }

    private void handleSendFile() {
        // Refresh peer list first
        refreshDiscoveredServers();
        
        // Give discovery a moment to update
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        
        // Check if there are any discovered peers
        if (serverListModel.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this,
                "No peers discovered on the network.\n\n" +
                "Make sure other devices are running the app\n" +
                "and have clicked 'Receive File'.\n\n" +
                "Would you like to enter IP address manually?",
                "No Peers Found",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (choice == JOptionPane.YES_OPTION) {
                // Use manual IP entry (original code)
                handleManualSend();
            }
            return;
        }

        // Show peer selection dialog
        String[] peers = new String[serverListModel.size()];
        for (int i = 0; i < serverListModel.size(); i++) {
            peers[i] = serverListModel.getElementAt(i);
        }

        String selectedPeer = (String) JOptionPane.showInputDialog(
            this,
            "Select a peer to send file to:",
            "Available Peers",
            JOptionPane.QUESTION_MESSAGE,
            null,
            peers,
            peers[0]
        );

        if (selectedPeer == null) return; // User cancelled

        // Parse host and port from selection (format: "192.168.1.5:5000")
        int start = selectedPeer.indexOf('(');
        int end = selectedPeer.indexOf(')');
        String ipPort = selectedPeer.substring(start + 1, end); // "192.168.137.60:5002"
        String[] parts = ipPort.split(":");
        String host = parts[0];
        int port = Integer.parseInt(parts[1]);

        // Now select file to send
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a file to send to " + selectedPeer);
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File selected = chooser.getSelectedFile();

        // Show progress dialog
        final JDialog progressDialog;
        final JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        JOptionPane pane = new JOptionPane(progressBar, JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
        progressDialog = pane.createDialog(this, "Sending file...");
        progressDialog.setModal(false);
        progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        progressDialog.setVisible(true);

        // Send file in background thread
        new Thread(() -> {
            try {
                Network.IntegrationFacade.sendFile(host, port, selected);
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(this, 
                        "File sent successfully!\n\nFile: " + selected.getName() + "\nTo: " + selectedPeer, 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(this, "Send failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "Gui-Send-Thread").start();
    }
    private void handleManualSend() {
        // Original behavior - manual IP entry
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select a file to send");
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File selected = chooser.getSelectedFile();

        String host = JOptionPane.showInputDialog(this, "Enter peer host (IP or hostname):", "localhost");
        if (host == null || host.trim().isEmpty()) return;

        String portStr = JOptionPane.showInputDialog(this, "Enter port:", "5000");
        if (portStr == null) return;
        int port;
        try { 
            port = Integer.parseInt(portStr.trim()); 
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid port", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        final JDialog progressDialog;
        final JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        JOptionPane pane = new JOptionPane(progressBar, JOptionPane.INFORMATION_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{}, null);
        progressDialog = pane.createDialog(this, "Sending file...");
        progressDialog.setModal(false);
        progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        progressDialog.setVisible(true);

        new Thread(() -> {
            try {
                Network.IntegrationFacade.sendFile(host.trim(), port, selected);
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(this, "Sent: " + selected.getName(), "Success", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(this, "Send failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "Gui-Send-Thread").start();
    }



    private void handleReceiveFile() {
    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Select directory to save incoming files");
    chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
    int res = chooser.showOpenDialog(this);
    if (res != JFileChooser.APPROVE_OPTION) return;
    File dir = chooser.getSelectedFile();

    String portStr = JOptionPane.showInputDialog(this, "Enter port to listen on:", "5000");
    if (portStr == null) return;
    int port;
    try { 
        port = Integer.parseInt(portStr.trim()); 
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Invalid port", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Start server in background AND advertise on network
    String username = currentUser;  // Or wherever you store user names
    Network.IntegrationFacade.startServer(5000, dir.toPath(), username);

    
    JOptionPane.showMessageDialog(this,
        "Receive server started on port " + port + "\n" +
        "Files will be saved to:\n" + dir.getAbsolutePath() + "\n\n" +
        "Your server is now visible to other peers on the network!",
        "Receive Mode Active",
        JOptionPane.INFORMATION_MESSAGE);
}

    
    private void showSettingsPage() {
        contentPanel.removeAll();
        
        JPanel settingsPanel = new JPanel();
        settingsPanel.setBackground(backgroundColor);
        settingsPanel.setLayout(new BoxLayout(settingsPanel, BoxLayout.Y_AXIS));
        settingsPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        settingsPanel.add(titleLabel);
        settingsPanel.add(Box.createVerticalStrut(20));
        
        JPanel formRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        formRow.setBackground(backgroundColor);
        JLabel usernameLbl = new JLabel("Username:");
        usernameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JTextField usernameField = new JTextField(20);
        usernameField.setText(currentUser != null ? currentUser : "Guest");
        usernameField.setPreferredSize(new Dimension(240, 32));
        JButton saveBtn = new JButton("Save");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveBtn.setBackground(primaryColor);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.setPreferredSize(new Dimension(90, 32));
        
        saveBtn.addActionListener(e -> {
            String name = usernameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Username cannot be empty.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            } else {
                currentUser = name;
                JOptionPane.showMessageDialog(this,
                    "Username updated to: " + currentUser,
                    "Saved",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        formRow.add(usernameLbl);
        formRow.add(usernameField);
        formRow.add(saveBtn);
        
        settingsPanel.add(formRow);
        
        contentPanel.add(settingsPanel, BorderLayout.NORTH);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(MainDashboard::new);
    }

    private void showP2PPage() {
    contentPanel.removeAll();

    // Main section: horizontal split for actions and available peers
    JPanel mainPanel = new JPanel(new GridBagLayout());
    mainPanel.setBackground(backgroundColor);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(30, 30, 30, 30);
    gbc.fill = GridBagConstraints.BOTH;
    gbc.gridy = 0;
    gbc.weighty = 1.0;

    // Left: Actions panel
    JPanel actionsPanel = new JPanel();
    actionsPanel.setBackground(backgroundColor);
    actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));

    JLabel titleLabel = new JLabel("P2P File Transfer");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
    titleLabel.setForeground(new Color(44, 62, 80));
    actionsPanel.add(titleLabel);
    actionsPanel.add(Box.createVerticalStrut(10));

    JLabel subtitleLabel = new JLabel("Transfer files directly between peers");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    subtitleLabel.setForeground(new Color(127, 140, 141));
    actionsPanel.add(subtitleLabel);
    actionsPanel.add(Box.createVerticalStrut(20));

    JLabel statusLabel = new JLabel("Status: Ready");
    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    statusLabel.setForeground(new Color(39, 174, 96));
    actionsPanel.add(statusLabel);
    actionsPanel.add(Box.createVerticalStrut(30));

    JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
    buttonRow.setBackground(backgroundColor);

    JButton sendBtn = createActionButton("Send File");
    JButton receiveBtn = createActionButton("Receive File");
    sendBtn.addActionListener(e -> handleSendFile());
    receiveBtn.addActionListener(e -> handleReceiveFile());

    buttonRow.add(sendBtn);
    buttonRow.add(receiveBtn);

    actionsPanel.add(buttonRow);

    gbc.gridx = 0;
    gbc.weightx = 0.45;
    mainPanel.add(actionsPanel, gbc);

    // Right: Available peers panel
    JPanel peersPanel = new JPanel(new BorderLayout(10, 10));
    peersPanel.setBackground(backgroundColor);

    JLabel serversLbl = new JLabel("Available Peers (LAN)");
    serversLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
    peersPanel.add(serversLbl, BorderLayout.NORTH);

    serverList.setVisibleRowCount(8);
    JScrollPane sp = new JScrollPane(serverList);
    sp.setPreferredSize(new Dimension(350, 180));
    peersPanel.add(sp, BorderLayout.CENTER);

    JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    listButtons.setBackground(backgroundColor);
    JButton refreshBtn = new JButton("Refresh");
    listButtons.add(refreshBtn);
    peersPanel.add(listButtons, BorderLayout.SOUTH);
    refreshBtn.addActionListener(ev -> refreshDiscoveredServers());

    gbc.gridx = 1;
    gbc.weightx = 0.55;
    mainPanel.add(peersPanel, gbc);

    contentPanel.add(mainPanel, BorderLayout.CENTER);
    contentPanel.revalidate();
    contentPanel.repaint();
}


    private void refreshDiscoveredServers() {
        try {
            if (serverListModel == null) return;
            Network.ServerDiscovery disc = Network.IntegrationFacade.startDiscovery();
            if (disc == null) return;
            List<Network.ServerDiscovery.Discovered> list = disc.getAvailableServers();
            SwingUtilities.invokeLater(() -> {
                serverListModel.clear();
                for (Network.ServerDiscovery.Discovered d : list) {
                    String name = peerStorage.getPeerUsername(d.host, d.serverPort);
                    if (name != null && !name.isEmpty()) {
                        serverListModel.addElement(name + " (" + d.host + ":" + d.serverPort + ")");
                    } else {
                        serverListModel.addElement(d.host + ":" + d.serverPort);
                    }
                }
            });
        } catch (Exception ignored) {}
    }

}
