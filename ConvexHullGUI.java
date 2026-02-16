import javax.swing.*; // imports Swing classes like:- --> JFrame,JPanel,JButton
import java.awt.*;      // imports graphics,color,point
import java.awt.event.*; // For handling mouse clicks and button clicks
import java.util.ArrayList; // used when we don't know size in advance,size increases automatically
import java.util.List; // allows you to use the List interface from the java.util package

// List is an interface in Java.It defines a blueprint for ordered collections.
//because we cannot create an object of List directly, because it is an interface.

public class ConvexHullGUI extends JPanel implements MouseListener {// handles mouse events

    private List<Point> points = new ArrayList<>();//points
    private List<Point> hull = new ArrayList<>(); //hull points

    public ConvexHullGUI() {
        addMouseListener(this);//registering the current object to listen for mouse events
        setBackground(new Color(245, 245, 245));
    }

    //DRAWING
    @Override //This method is overriding a method from a parent class or interface
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw Points
        for (Point p : points) {

            // Point
            g2.setColor(new Color(30, 144, 255));
            g2.fillOval(p.x - 5, p.y - 5, 10, 10);

            // Coordinates
            g2.setColor(Color.BLACK);
            g2.drawString("(" + p.x + ", " + p.y + ")", p.x + 8, p.y - 8);
        }

        // Draw Convex Hull
        if (hull.size() > 1) {

            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(3));

            for (int i = 0; i < hull.size() - 1; i++) {
                Point p1 = hull.get(i);
                Point p2 = hull.get(i + 1);
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
            }

            // Close polygon
            if (hull.size() > 2) {
                Point first = hull.get(0);
                Point last = hull.get(hull.size() - 1);
                g2.drawLine(last.x, last.y, first.x, first.y);
            }
        }
    }

    // ================= ORIENTATION FUNCTION =================
    private int orientation(Point p, Point q, Point r) {
        int val = (q.y - p.y) * (r.x - q.x)
                - (q.x - p.x) * (r.y - q.y);

        if (val == 0) return 0;          // Collinear
        return (val > 0) ? 1 : 2;        // 1 = Clockwise, 2 = Counterclockwise
    }

    // ================= JARVIS MARCH =================
    private void computeHull() {

        hull.clear();
        int n = points.size();

        if (n < 3) {
            JOptionPane.showMessageDialog(this,
                    "At least 3 points required!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        new Thread(() -> {

            int leftmost = 0;
            for (int i = 1; i < n; i++) {
                if (points.get(i).x < points.get(leftmost).x)
                    leftmost = i;
            }

            int p = leftmost, q;

            do {
                hull.add(points.get(p));
                repaint();

                try { Thread.sleep(700); } catch (InterruptedException e) {}

                q = (p + 1) % n;

                for (int i = 0; i < n; i++) {
                    if (orientation(points.get(p), points.get(i), points.get(q)) == 2)
                        q = i;
                }

                p = q;

            } while (p != leftmost);

            repaint();

            // Print hull points in console
            System.out.println("\nConvex Hull Points (in order):");
            for (Point pt : hull) {
                System.out.println("(" + pt.x + ", " + pt.y + ")");
            }

        }).start();
    }

    // ================= CLEAR FUNCTION =================
    private void clearAll() {
        points.clear();
        hull.clear();
        repaint();
    }

    // ================= MOUSE CLICK =================
    @Override
    public void mouseClicked(MouseEvent e) {
        points.add(e.getPoint());
        hull.clear();
        repaint();
    }

    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    // ================= MAIN METHOD =================
    public static void main(String[] args) {

        JFrame frame = new JFrame("Convex Hull - Jarvis March Algorithm");

        ConvexHullGUI panel = new ConvexHullGUI();

        JButton hullButton = new JButton("Compute Hull");
        hullButton.setBackground(new Color(60, 179, 113));
        hullButton.setForeground(Color.WHITE);
        hullButton.setFocusPainted(false);
        hullButton.addActionListener(e -> panel.computeHull());

        JButton clearButton = new JButton("Clear");
        clearButton.setBackground(new Color(220, 20, 60));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> panel.clearAll());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(230, 230, 230));
        buttonPanel.add(hullButton);
        buttonPanel.add(clearButton);

        frame.setLayout(new BorderLayout());
        frame.add(panel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setSize(900, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
