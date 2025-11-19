import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;

public class ImageEncryptionDecryption extends JFrame {

    private JTextArea logArea;
    private JTextField keyField;
    private JLabel imageLabel;
    private JPanel imagePanel;

    public ImageEncryptionDecryption() {
        setTitle("Image Encryption and Decryption");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.LIGHT_GRAY);

        JButton encryptButton = new JButton("Encrypt Image");
        encryptButton.setBackground(Color.DARK_GRAY);
        encryptButton.setForeground(Color.WHITE);
        encryptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String encryptionKey = keyField.getText();
                if (encryptionKey == null || encryptionKey.isEmpty()) {
                    encryptionKey = generateKey();
                    logArea.append("Generated Encryption Key: " + encryptionKey + "\n");
                }
                encryptImage(encryptionKey);
            }
        });

        JButton decryptButton = new JButton("Decrypt Image");
        decryptButton.setBackground(Color.DARK_GRAY);
        decryptButton.setForeground(Color.WHITE);
        decryptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String decryptionKey = keyField.getText();
                if (decryptionKey == null || decryptionKey.isEmpty()) {
                    logArea.append("Please enter the decryption key.\n");
                } else {
                    decryptImage(decryptionKey);
                }
            }
        });

        JLabel keyLabel = new JLabel("Enter Key:");
        keyField = new JTextField(20);

        buttonPanel.add(encryptButton);
        buttonPanel.add(decryptButton);
        buttonPanel.add(keyLabel);
        buttonPanel.add(keyField);

        logArea = new JTextArea(15, 30);
        logArea.setEditable(false);
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(logArea);

        imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imagePanel.setBackground(Color.WHITE);

        imageLabel = new JLabel("", SwingConstants.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);
        mainPanel.add(imagePanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private String generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128);
            SecretKey secretKey = keyGenerator.generateKey();
            return bytesToHex(secretKey.getEncoded());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void encryptImage(String encryptionKey) {
        try {
            File inputFile = selectFile("Select Image to Encrypt", "Image Files", "jpg", "jpeg", "png");
            if (inputFile == null) {
                logArea.append("No file selected for encryption.\n");
                return;
            }

            byte[] inputBytes = Files.readAllBytes(inputFile.toPath());

            ImageIcon imageIcon = new ImageIcon(inputBytes);
            imageLabel.setIcon(imageIcon);

            byte[] encryptedBytes = encrypt(inputBytes, encryptionKey);

            // Overwrite the original file with encrypted data
            try (FileOutputStream outputStream = new FileOutputStream(inputFile)) {
                outputStream.write(encryptedBytes);
            }

            logArea.append("Image encrypted and saved successfully at " + inputFile.getAbsolutePath() + "\n");
            imageLabel.setIcon(null);  // Hide the image after encryption
        } catch (Exception ex) {
            logArea.append("Error: " + ex.getMessage() + "\n");
        }
    }

    private void decryptImage(String decryptionKey) {
        try {
            File inputFile = selectFile("Select Encrypted Image", "Encrypted Files", "enc", "jpg", "jpeg", "png");
            if (inputFile == null) {
                logArea.append("No file selected for decryption.\n");
                return;
            }

            byte[] encryptedBytes = Files.readAllBytes(inputFile.toPath());

            byte[] decryptedBytes = decrypt(encryptedBytes, decryptionKey);

            // Overwrite the original file with decrypted data
            try (FileOutputStream outputStream = new FileOutputStream(inputFile)) {
                outputStream.write(decryptedBytes);
            }

            logArea.append("Image decrypted and saved successfully at " + inputFile.getAbsolutePath() + "\n");

            ImageIcon imageIcon = new ImageIcon(decryptedBytes);
            imageLabel.setIcon(imageIcon);  // Show the image after decryption
        } catch (Exception ex) {
            logArea.append("Error: " + ex.getMessage() + "\n");
        }
    }

    private File selectFile(String dialogTitle, String fileTypeDescription, String... fileExtensions) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(dialogTitle);
        FileNameExtensionFilter filter = new FileNameExtensionFilter(fileTypeDescription, fileExtensions);
        fileChooser.setFileFilter(filter);
        int userSelection = fileChooser.showOpenDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile();
        } else {
            return null;
        }
    }

    private byte[] encrypt(byte[] data, String key) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(hexToBytes(key), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        return cipher.doFinal(data);
    }

    private byte[] decrypt(byte[] data, String key) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(hexToBytes(key), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        return cipher.doFinal(data);
    }

    private static byte[] hexToBytes(String hexString) {
        int len = hexString.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4)
                    + Character.digit(hexString.charAt(i + 1), 16));
        }
        return data;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new ImageEncryptionDecryption().setVisible(true);
            }
        });
    }
}
