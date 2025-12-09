import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.awt.Robot;
import java.awt.Rectangle;
import java.awt.Point;

public class Main {
    static Point start;
    static Rectangle captureRect;
    static JFrame hiddenFrame;
    
    public static void main(String[] args) {
        // Crează fereastră ascunsă pentru capturarea tastelor globale
        createHiddenFrame();
        
        // Setup tray icon
        setupTray();
        
        System.out.println("✓ Screenshot Tool pornit");
        System.out.println("✓ Click pe icon sau apasă Ctrl+Q în fereastra tool-ului");
    }
    
    // FEREASTRĂ ASCUNSĂ PENTRU HOTKEY
    private static void createHiddenFrame() {
        hiddenFrame = new JFrame("Screenshot Tool");
        hiddenFrame.setSize(300, 100);
        hiddenFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        JLabel label = new JLabel("<html><center>Screenshot Tool Activ<br>" +
                                  "Apasă Ctrl+Q aici sau<br>" +
                                  "Click pe tray icon</center></html>");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        hiddenFrame.add(label);
        
        // Adaugă KeyListener pentru Ctrl+Q
        hiddenFrame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Ctrl+Q
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_Q) {
                    openCaptureWindow();
                }
            }
        });
        
        // Buton pentru captură manuală
        JButton captureBtn = new JButton("Captură (Ctrl+Q)");
        captureBtn.addActionListener(e -> openCaptureWindow());
        hiddenFrame.add(captureBtn, BorderLayout.SOUTH);
        
        // Centrează și afișează
        hiddenFrame.setLocationRelativeTo(null);
        hiddenFrame.setVisible(true);
        hiddenFrame.setAlwaysOnTop(true);
        
        // Adaugă handler pentru închidere
        hiddenFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                    hiddenFrame,
                    "Închizi Screenshot Tool?",
                    "Confirmare",
                    JOptionPane.YES_NO_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }
    
    // SYSTEM TRAY ICON
    private static void setupTray() {
        if (!SystemTray.isSupported()) {
            System.out.println("⚠ System tray nu e suportat");
            return;
        }
        
        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image img = createDefaultIcon();
            
            PopupMenu menu = new PopupMenu();
            
            MenuItem captureItem = new MenuItem("📸 Captură Screenshot");
            captureItem.addActionListener(e -> openCaptureWindow());
            menu.add(captureItem);
            
            MenuItem showItem = new MenuItem("👁 Arată Fereastra");
            showItem.addActionListener(e -> {
                hiddenFrame.setVisible(true);
                hiddenFrame.requestFocus();
            });
            menu.add(showItem);
            
            MenuItem hideItem = new MenuItem("🙈 Ascunde Fereastra");
            hideItem.addActionListener(e -> hiddenFrame.setVisible(false));
            menu.add(hideItem);
            
            menu.addSeparator();
            
            MenuItem exitItem = new MenuItem("❌ Ieșire");
            exitItem.addActionListener(e -> System.exit(0));
            menu.add(exitItem);
            
            TrayIcon icon = new TrayIcon(img, "Screenshot Tool - Ctrl+Q", menu);
            icon.setImageAutoSize(true);
            
            // Dublu-click pentru captură
            icon.addActionListener(e -> openCaptureWindow());
            
            tray.add(icon);
            System.out.println("✓ Tray icon adăugat");
            
        } catch (Exception ex) {
            System.err.println("⚠ Eroare tray icon: " + ex.getMessage());
        }
    }
    
    // Crează iconiță simplă
    private static Image createDefaultIcon() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Fundal albastru
        g.setColor(new Color(30, 144, 255));
        g.fillRoundRect(0, 0, 16, 16, 4, 4);
        
        // Camera icon simplă
        g.setColor(Color.WHITE);
        g.fillRect(5, 6, 6, 5);
        g.fillRect(7, 4, 2, 2);
        
        g.dispose();
        return img;
    }
    
    // FEREASTRĂ DE CAPTURĂ
    private static void openCaptureWindow() {
        JFrame capture = new JFrame() {
            @Override
            public void paint(Graphics g) {
                super.paint(g);
                if (captureRect != null) {
                    Graphics2D g2 = (Graphics2D) g;
                    
                    // Dreptunghi semi-transparent
                    g2.setColor(new Color(0, 150, 255, 100));
                    g2.fillRect(captureRect.x, captureRect.y, 
                               captureRect.width, captureRect.height);
                    
                    // Contur
                    g2.setColor(new Color(0, 150, 255));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRect(captureRect.x, captureRect.y, 
                               captureRect.width, captureRect.height);
                    
                    // Dimensiuni
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial", Font.BOLD, 14));
                    String size = captureRect.width + " × " + captureRect.height + " px";
                    
                    // Fundal pentru text
                    FontMetrics fm = g2.getFontMetrics();
                    int textWidth = fm.stringWidth(size);
                    g2.setColor(new Color(0, 0, 0, 200));
                    g2.fillRect(captureRect.x, captureRect.y - 20, textWidth + 10, 18);
                    
                    g2.setColor(Color.WHITE);
                    g2.drawString(size, captureRect.x + 5, captureRect.y - 5);
                }
            }
        };
        
        // Dimensiune fullscreen
        capture.setUndecorated(true);  // Fără margini
        capture.setExtendedState(JFrame.MAXIMIZED_BOTH);  // Fullscreen
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment()
                                               .getDefaultScreenDevice();
        Rectangle screenBounds = gd.getDefaultConfiguration().getBounds();
        capture.setBounds(screenBounds);
        capture.setAlwaysOnTop(true);
        capture.setOpacity(0.3f);  // Semi-transparent
        capture.setBackground(new Color(0, 0, 0));
        capture.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        
        // ESC pentru anulare
        capture.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    captureRect = null;
                    capture.dispose();
                }
            }
        });
        
        capture.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                start = e.getPoint();
                captureRect = null;
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (captureRect != null && captureRect.width > 5 && captureRect.height > 5) {
                    // Salvează dreptunghiul înainte de a-l reseta
                    final Rectangle finalRect = new Rectangle(captureRect);
                    capture.setVisible(false);
                    
                    // Așteaptă puțin să dispară fereastra
                    Timer timer = new Timer(100, evt -> {
                        try {
                            doScreenshot(finalRect);
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null, 
                                "Eroare: " + ex.getMessage(),
                                "Eroare Screenshot",
                                JOptionPane.ERROR_MESSAGE);
                            ex.printStackTrace();
                        }
                        capture.dispose();
                    });
                    timer.setRepeats(false);
                    timer.start();
                } else {
                    capture.dispose();
                }
                captureRect = null;
            }
        });
        
        capture.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int x = Math.min(start.x, e.getX());
                int y = Math.min(start.y, e.getY());
                int w = Math.abs(start.x - e.getX());
                int h = Math.abs(start.y - e.getY());
                captureRect = new Rectangle(x, y, w, h);
                capture.repaint();
            }
        });
        
        capture.setVisible(true);
        capture.requestFocus();
    }
    
    // SALVARE SCREENSHOT
    private static void doScreenshot(Rectangle rect) throws Exception {
        if (rect == null || rect.width <= 0 || rect.height <= 0) {
            throw new Exception("Zonă invalidă selectată!");
        }
        
        Robot r = new Robot();
        BufferedImage img = r.createScreenCapture(rect);
        
        // Crează folderul dacă nu există
        File dir = new File("C:\\Depozit\\Laboaratoare\\SO\\Lucur_individual\\shared");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // Nume cu timestamp
        File f = new File(dir, "screencrack.png" );
        
        ImageIO.write(img, "png", f);
        System.out.println("✓ Screenshot salvat: " + f.getName());
        
        // Notificare tray
        if (SystemTray.isSupported()) {
            SystemTray tray = SystemTray.getSystemTray();
            if (tray.getTrayIcons().length > 0) {
                tray.getTrayIcons()[0].displayMessage(
                    "Screenshot Salvat ✓", 
                    f.getName() + "\n" + rect.width + "×" + rect.height + " px", 
                    TrayIcon.MessageType.INFO
                );
            }
        }
    }
}