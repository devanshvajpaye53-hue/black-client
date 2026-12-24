package com.blackclient.launcher.ui;

import com.blackclient.theme.BlackTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

/**
 * Custom obsidian-themed Swing component library with smooth transitions,
 * matte black/charcoal cards, dark brown accents, and subtle grey borders.
 */
public final class ObsidianComponents {
    public static final Font FONT_REGULAR = pickFont(Font.PLAIN, 13);
    public static final Font FONT_MEDIUM = pickFont(Font.BOLD, 13);
    public static final Font FONT_SMALL = pickFont(Font.PLAIN, 11);
    public static final Font FONT_TITLE = pickFont(Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = pickFont(Font.BOLD, 15);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 11);

    private ObsidianComponents() {
    }

    private static Font pickFont(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    public static Color c(int argb) {
        return new Color(argb, true);
    }

    public static Color lerp(Color a, Color b, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * k),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * k),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * k),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * k)
        );
    }

    public static JLabel heading(String text, Supplier<BlackTheme> theme) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(c(theme.get().textPrimary()));
        return label;
    }

    public static JLabel sectionTitle(String text, Supplier<BlackTheme> theme) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(c(theme.get().textPrimary()));
        return label;
    }

    public static JLabel muted(String text, Supplier<BlackTheme> theme) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_REGULAR);
        label.setForeground(c(theme.get().textMuted()));
        return label;
    }

    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(pickFont(Font.BOLD, 10));
        label.setForeground(fg);
        label.setOpaque(false);
        label.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return label;
    }

    /**
     * Rounded matte obsidian card container with subtle hairline border.
     */
    public static class ObsidianCard extends JPanel {
        private final Supplier<BlackTheme> theme;
        private final int radius;
        private final boolean elevated;

        public ObsidianCard(Supplier<BlackTheme> theme) {
            this(theme, 12, true);
        }

        public ObsidianCard(Supplier<BlackTheme> theme, int radius, boolean elevated) {
            this.theme = theme;
            this.radius = radius;
            this.elevated = elevated;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            BlackTheme t = theme.get();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c(elevated ? t.card() : t.surface()));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(c(t.border()));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Button with smooth animated hover transition in Obsidian or Bronze Accent style.
     */
    public static class ObsidianButton extends JButton {
        public enum Variant {
            PRIMARY, SECONDARY, GHOST, DANGER
        }

        private final Supplier<BlackTheme> theme;
        private final Variant variant;
        private float hover = 0f;
        private boolean hovered = false;
        private boolean pressed = false;
        private final Timer animTimer;

        public ObsidianButton(String text, Variant variant, Supplier<BlackTheme> theme) {
            super(text);
            this.theme = theme;
            this.variant = variant;
            setFont(FONT_MEDIUM);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

            animTimer = new Timer(16, e -> {
                float target = hovered ? 1f : 0f;
                hover += (target - hover) * 0.25f;
                if (Math.abs(target - hover) < 0.02f) {
                    hover = target;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    animTimer.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    animTimer.start();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            BlackTheme t = theme.get();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color base;
            Color hoverCol;
            Color borderCol;
            Color fg;
            switch (variant) {
                case PRIMARY -> {
                    base = c(t.accent());
                    hoverCol = c(t.accentHover());
                    borderCol = c(BlackTheme.brighten(t.accent(), 0.20f));
                    fg = c(0xFFF6F0EB);
                }
                case DANGER -> {
                    base = c(0xFF472524);
                    hoverCol = c(0xFF6B312F);
                    borderCol = c(t.danger());
                    fg = c(0xFFF5DADA);
                }
                case GHOST -> {
                    base = new Color(0, 0, 0, 0);
                    hoverCol = c(t.secondary());
                    borderCol = new Color(0, 0, 0, 0);
                    fg = c(t.textMuted());
                }
                default -> {
                    base = c(t.surface());
                    hoverCol = c(t.secondary());
                    borderCol = c(t.border());
                    fg = c(t.textPrimary());
                }
            }

            if (!isEnabled()) {
                base = c(t.surface());
                hoverCol = base;
                borderCol = c(t.border());
                fg = c(BlackTheme.withAlpha(t.textMuted(), 120));
            }

            Color fill = lerp(base, hoverCol, pressed ? 0.6f : hover);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
            if (borderCol.getAlpha() > 0) {
                g2.setColor(borderCol);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 10, 10));
            }

            g2.setFont(getFont());
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }
    }

    /**
     * Sidebar navigation item with crisp minimal vector icon and bronze active indicator.
     */
    public static class NavButton extends JButton {
        private final Supplier<BlackTheme> theme;
        private final String iconKind;
        private boolean active = false;
        private boolean hovered = false;

        public NavButton(String text, String iconKind, Supplier<BlackTheme> theme) {
            super(text);
            this.theme = theme;
            this.iconKind = iconKind;
            setFont(FONT_MEDIUM);
            setHorizontalAlignment(LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(204, 40));
            setMaximumSize(new Dimension(220, 40));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            BlackTheme t = theme.get();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(c(t.secondary()));
                g2.fill(new RoundRectangle2D.Double(4, 2, getWidth() - 8, getHeight() - 4, 10, 10));
                g2.setColor(c(t.accentHover()));
                g2.fill(new RoundRectangle2D.Double(4, 10, 3, getHeight() - 20, 3, 3));
            } else if (hovered) {
                g2.setColor(c(BlackTheme.withAlpha(t.card(), 200)));
                g2.fill(new RoundRectangle2D.Double(4, 2, getWidth() - 8, getHeight() - 4, 10, 10));
            }

            Color fg = active ? c(t.textPrimary()) : (hovered ? c(t.textPrimary()) : c(t.textMuted()));
            drawIcon(g2, 20, getHeight() / 2, active ? c(t.accentHover()) : fg);

            g2.setFont(getFont());
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 40, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }

        private void drawIcon(Graphics2D g, int cx, int cy, Color col) {
            g.setColor(col);
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (iconKind) {
                case "home" -> {
                    g.drawLine(cx - 6, cy, cx, cy - 6);
                    g.drawLine(cx, cy - 6, cx + 6, cy);
                    g.drawRect(cx - 4, cy, 8, 6);
                }
                case "versions" -> {
                    g.drawRect(cx - 6, cy - 5, 12, 10);
                    g.drawLine(cx - 3, cy - 1, cx + 3, cy - 1);
                    g.drawLine(cx - 3, cy + 2, cx + 1, cy + 2);
                }
                case "mods" -> {
                    g.drawRect(cx - 6, cy - 6, 5, 5);
                    g.drawRect(cx + 1, cy - 6, 5, 5);
                    g.drawRect(cx - 6, cy + 1, 5, 5);
                    g.drawRect(cx + 1, cy + 1, 5, 5);
                }
                case "accounts" -> {
                    g.drawOval(cx - 3, cy - 6, 6, 6);
                    g.drawArc(cx - 6, cy + 1, 12, 8, 0, 180);
                }
                case "perf" -> {
                    g.drawLine(cx - 6, cy + 5, cx - 6, cy + 1);
                    g.drawLine(cx - 2, cy + 5, cx - 2, cy - 3);
                    g.drawLine(cx + 2, cy + 5, cx + 2, cy - 1);
                    g.drawLine(cx + 6, cy + 5, cx + 6, cy - 6);
                }
                case "changelog" -> {
                    g.drawRect(cx - 5, cy - 6, 10, 12);
                    g.drawLine(cx - 2, cy - 2, cx + 2, cy - 2);
                    g.drawLine(cx - 2, cy + 2, cx + 2, cy + 2);
                }
                default -> { // settings
                    g.drawOval(cx - 4, cy - 4, 8, 8);
                    g.drawOval(cx - 1, cy - 1, 2, 2);
                    g.drawLine(cx, cy - 7, cx, cy - 4);
                    g.drawLine(cx, cy + 4, cx, cy + 7);
                    g.drawLine(cx - 7, cy, cx - 4, cy);
                    g.drawLine(cx + 4, cy, cx + 7, cy);
                }
            }
        }
    }

    /**
     * Smooth animated toggle switch.
     */
    public static class ObsidianToggle extends JComponent {
        private final Supplier<BlackTheme> theme;
        private boolean selected;
        private float progress;
        private final Timer anim;
        private java.util.function.Consumer<Boolean> onChange;

        public ObsidianToggle(boolean initial, Supplier<BlackTheme> theme) {
            this.theme = theme;
            this.selected = initial;
            this.progress = initial ? 1f : 0f;
            setPreferredSize(new Dimension(42, 22));
            setMaximumSize(new Dimension(42, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            anim = new Timer(16, e -> {
                float target = selected ? 1f : 0f;
                progress += (target - progress) * 0.28f;
                if (Math.abs(target - progress) < 0.02f) {
                    progress = target;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!isEnabled()) return;
                    selected = !selected;
                    anim.start();
                    if (onChange != null) onChange.accept(selected);
                }
            });
        }

        public boolean isSelected() {
            return selected;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
            this.progress = selected ? 1f : 0f;
            repaint();
        }

        public void setOnChange(java.util.function.Consumer<Boolean> onChange) {
            this.onChange = onChange;
        }

        @Override
        protected void paintComponent(Graphics g) {
            BlackTheme t = theme.get();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color track = lerp(c(t.surface()), c(t.accent()), progress);
            g2.setColor(track);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
            g2.setColor(c(selected ? t.accentHover() : t.border()));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, getHeight(), getHeight()));

            int knobSize = getHeight() - 6;
            int knobX = Math.round(3 + (getWidth() - knobSize - 6) * progress);
            g2.setColor(c(t.textPrimary()));
            g2.fillOval(knobX, 3, knobSize, knobSize);
            g2.dispose();
        }
    }

    public static JTextField textField(String initial, Supplier<BlackTheme> theme) {
        BlackTheme t = theme.get();
        JTextField field = new JTextField(initial);
        field.setFont(FONT_REGULAR);
        field.setBackground(c(t.surface()));
        field.setForeground(c(t.textPrimary()));
        field.setCaretColor(c(t.textPrimary()));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(c(t.border()), 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return field;
    }

    public static <T> JComboBox<T> comboBox(Supplier<BlackTheme> theme) {
        BlackTheme t = theme.get();
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(FONT_REGULAR);
        combo.setBackground(c(t.surface()));
        combo.setForeground(c(t.textPrimary()));
        combo.setBorder(BorderFactory.createLineBorder(c(t.border()), 1, true));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton("▾");
                btn.setFont(FONT_SMALL);
                btn.setBackground(c(t.surface()));
                btn.setForeground(c(t.textMuted()));
                btn.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 8));
                btn.setFocusPainted(false);
                btn.setContentAreaFilled(false);
                return btn;
            }
        });
        combo.setRenderer(new ListCellRenderer<>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends T> list, T value, int index, boolean isSelected, boolean cellHasFocus) {
                BlackTheme ct = theme.get();
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setOpaque(true);
                label.setFont(FONT_REGULAR);
                label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                label.setBackground(c(isSelected ? ct.secondary() : ct.surface()));
                label.setForeground(c(isSelected ? ct.textPrimary() : ct.textMuted()));
                return label;
            }
        });
        return combo;
    }

    public static JScrollPane scrollPane(Component view, Supplier<BlackTheme> theme) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        sp.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = c(theme.get().border());
                this.trackColor = c(theme.get().background());
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroBtn();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroBtn();
            }

            private JButton zeroBtn() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintThumb(Graphics g, JComponent comp, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c(theme.get().border()));
                g2.fill(new RoundRectangle2D.Double(r.x + 1, r.y + 2, r.width - 2, r.height - 4, 6, 6));
                g2.dispose();
            }
        });
        return sp;
    }

    public static ObsidianCard statCard(String title, JLabel valueLabel, JLabel subLabel, Supplier<BlackTheme> theme) {
        ObsidianCard card = new ObsidianCard(theme, 12, true);
        card.setLayout(new BorderLayout(0, 6));
        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(pickFont(Font.BOLD, 10));
        t.setForeground(c(theme.get().textMuted()));
        valueLabel.setFont(pickFont(Font.BOLD, 18));
        valueLabel.setForeground(c(theme.get().textPrimary()));
        subLabel.setFont(FONT_SMALL);
        subLabel.setForeground(c(theme.get().textMuted()));
        card.add(t, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);
        return card;
    }
}
