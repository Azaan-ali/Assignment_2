import org.example.model.*;
import org.example.dao.Data;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ganttChart extends JFrame {

    public ganttChart() {
        setTitle("Gantt Chart - Project View");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        List<Task> tasks = Data.tasks;
        Project project = Data.project;

        GanttPanel ganttPanel = new GanttPanel(project.getTasks());
        JScrollPane scrollPane = new JScrollPane(ganttPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    //  GANTT PANEL
        static class GanttPanel extends JPanel {
        private final List<BaseTask> tasks;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd");
        private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            // bar hit info for hover
            private static class BarInfo {
                Rectangle rect;
                LocalDateTime start;
                LocalDateTime end;
                BaseTask task;
                Color color;
                BarInfo(Rectangle r, LocalDateTime s, LocalDateTime e, BaseTask t, Color c) { rect = r; start = s; end = e; task = t; color = c; }
            }
            private final java.util.List<BarInfo> barInfos = new ArrayList<>();
            private int hoveredIndex = -1;

        public GanttPanel(List<BaseTask> tasks) {
            this.tasks = tasks;
            setBackground(Color.WHITE);
            // mouse hover for tooltips and highlight
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (barInfos.isEmpty()) return;
                    int found = -1;
                    for (int i = 0; i < barInfos.size(); i++) {
                        if (barInfos.get(i).rect.contains(e.getPoint())) { found = i; break; }
                    }
                    if (found != hoveredIndex) {
                        hoveredIndex = found;
                        if (hoveredIndex >= 0) {
                            BarInfo bi = barInfos.get(hoveredIndex);
                            String txt = dateFormatter.format(bi.start) + " " + timeFormatter.format(bi.start)
                                    + " → " + dateFormatter.format(bi.end) + " " + timeFormatter.format(bi.end);
                            setToolTipText(txt);
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        setToolTipText(null);
                        repaint();
                    }
                }
            });
        }

    @Override
    public Dimension getPreferredSize() {
        int rowHeight = 90; // vertical space between tasks
        int minHeight = 200 + tasks.size() * rowHeight;

        // compute project start and end
        LocalDateTime minStart = tasks.stream()
            .map(t -> LocalDateTime.of(t.getStartDate(), t.getStartTime()))
            .min(LocalDateTime::compareTo)
            .orElse(LocalDateTime.now());

        LocalDateTime maxEnd = tasks.stream()
            .map(t -> LocalDateTime.of(t.getEndDate(), t.getEndTime()))
            .max(LocalDateTime::compareTo)
            .orElse(minStart.plusDays(5));
        maxEnd = maxEnd.plusDays(1);

        // unique start/end dateTimes
        java.util.TreeSet<LocalDateTime> unique = new java.util.TreeSet<>();
        for (BaseTask t : tasks) {
        unique.add(LocalDateTime.of(t.getStartDate(), t.getStartTime()));
        unique.add(LocalDateTime.of(t.getEndDate(), t.getEndTime()));
        }

        int maxTicks = 12; // compress if more than this
        int ticksCount = Math.min(Math.max(2, unique.size()), maxTicks);

        int slotWidth = 120; // default pixel width per tick
        int timelineWidth = Math.max(800, (ticksCount - 1) * slotWidth + 300);

        return new Dimension(timelineWidth, minHeight);
    }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            FontMetrics fm = g.getFontMetrics();

            //  longest label width
            int longestLabelWidth = tasks.stream()
                    .mapToInt(t -> fm.stringWidth(t.getTitle() + (t instanceof GroupTask ? " (Group)" : " (Individual)")))
                    .max()
                    .orElse(150);

            int leftMargin = longestLabelWidth + 110; //  Y-axis wider
            int topMargin = 90;
            int rowHeight = 80;
            int barHeight = 36; // thicker bar

            // compute project start and end
            LocalDateTime minStart = tasks.stream()
                    .map(t -> LocalDateTime.of(t.getStartDate(), t.getStartTime()))
                    .min(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.now());

            LocalDateTime maxEnd = tasks.stream()
                    .map(t -> LocalDateTime.of(t.getEndDate(), t.getEndTime()))
                    .max(LocalDateTime::compareTo)
                    .orElse(minStart.plusDays(5));
            maxEnd = maxEnd.plusDays(1);

            java.util.List<LocalDateTime> rawTicks = new java.util.ArrayList<>();
            java.util.TreeSet<LocalDateTime> uniq = new java.util.TreeSet<>();
            for (BaseTask t : tasks) {
                uniq.add(LocalDateTime.of(t.getStartDate(), t.getStartTime()));
                uniq.add(LocalDateTime.of(t.getEndDate(), t.getEndTime()));
            }
            rawTicks.addAll(uniq);

            int maxTicks = 12;
            java.util.List<LocalDateTime> ticks = new java.util.ArrayList<>();
            if (rawTicks.size() <= maxTicks) {
                ticks.addAll(rawTicks);
            } else {
                long totalSeconds = Math.max(1, ChronoUnit.SECONDS.between(minStart, maxEnd));
                for (int i = 0; i < maxTicks; i++) {
                    long add = (totalSeconds * i) / (maxTicks - 1);
                    ticks.add(minStart.plusSeconds(add));
                }
            }

            int slots = Math.max(1, ticks.size() - 1);
            int availableWidth = Math.max(800, getWidth() - leftMargin - 120);
            int slotWidth = Math.max(60, availableWidth / slots);
            int timelineWidth = slotWidth * slots;

            int sampleW = 0;
            for (LocalDateTime dt : ticks) {
                sampleW = Math.max(sampleW, fm.stringWidth(dateFormatter.format(dt)));
                sampleW = Math.max(sampleW, fm.stringWidth(timeFormatter.format(dt)));
            }
            int step = 1;
            if (slotWidth > 0) step = Math.max(1, (sampleW / slotWidth) + 1);

            java.util.function.Function<LocalDateTime, Integer> toX;
            if (ticks.size() == 1) {
                toX = dt -> leftMargin;
            } else {
                toX = dt -> {
                    int bestIdx = 0;
                    long bestDiff = Long.MAX_VALUE;
                    for (int i = 0; i < ticks.size(); i++) {
                        long diff = Math.abs(ChronoUnit.SECONDS.between(ticks.get(i), dt));
                        if (diff < bestDiff) { bestDiff = diff; bestIdx = i; }
                    }
                    return leftMargin + bestIdx * slotWidth;
                };
            }

            g.setColor(new Color(235, 235, 235));
            int lastLabelRight = -9999;
            int labelPadding = 8;
            for (int i = 0; i < ticks.size(); i++) {
                LocalDateTime dt = ticks.get(i);
                int x = toX.apply(dt);
                // grid
                g.drawLine(x, topMargin - 50, x, topMargin + tasks.size() * rowHeight);

                if (i % step == 0) {
                    String dateStr = dateFormatter.format(dt);
                    String timeStr = timeFormatter.format(dt);
                    int wDate = fm.stringWidth(dateStr);
                    int wTime = fm.stringWidth(timeStr);
                    int w = Math.max(wDate, wTime);

                    int left = x - w / 2;
                    int right = left + w;
                    if (left > lastLabelRight + labelPadding) {
                        g.setColor(Color.DARK_GRAY);
                        g.drawString(dateStr, left, topMargin - 48);
                        g.drawString(timeStr, left, topMargin - 28);
                        g.setColor(new Color(235, 235, 235));
                        lastLabelRight = right;
                    }
                }
            }

            // color palette
            Color[] palette = new Color[]{
                    new Color(90, 150, 255), new Color(255, 150, 90), new Color(120, 220, 120),
                    new Color(200, 120, 255), new Color(255, 200, 90), new Color(140, 200, 220)
            };

            int y = topMargin;
            int idx = 0;
            final int MIN_BAR_WIDTH = 60; //  very short tasks are visible
            final int TIME_INLINE_THRESHOLD = 80; 
            barInfos.clear();
            for (BaseTask t : tasks) {
                LocalDateTime start = LocalDateTime.of(t.getStartDate(), t.getStartTime());
                LocalDateTime end = LocalDateTime.of(t.getEndDate(), t.getEndTime());

                int xStartRaw = toX.apply(start);
                int xEndRaw = toX.apply(end);

                int x1 = Math.min(xStartRaw, xEndRaw);
                int x2 = Math.max(xStartRaw, xEndRaw);

                if (x2 - x1 < MIN_BAR_WIDTH) {
                    x2 = x1 + MIN_BAR_WIDTH;
                }

                String label = t.getTitle() + (t instanceof GroupTask ? " (Group)" : " (Individual)");

                Color col = palette[idx % palette.length];
                int swatchSize = 12;
                int swX = leftMargin - longestLabelWidth - 60;
                g.setColor(col);
                g.fillRoundRect(swX, y + (rowHeight - swatchSize) / 2, swatchSize, swatchSize, 4, 4);

                int maxLabelWidth = longestLabelWidth;
                String fitLabel = label;
                if (fm.stringWidth(fitLabel) > maxLabelWidth) {
                    while (fitLabel.length() > 0 && fm.stringWidth(fitLabel + "...") > maxLabelWidth) {
                        fitLabel = fitLabel.substring(0, fitLabel.length() - 1);
                    }
                    fitLabel = fitLabel + "...";
                }
                g.setColor(Color.BLACK);
                g.drawString(fitLabel, swX + swatchSize + 8, y + rowHeight / 2 + 5);

                // bar
                int barX = x1;
                int barW = Math.max(4, x2 - x1);
                g.setColor(col);
                g.fillRoundRect(barX, y + (rowHeight - barHeight) / 2, barW, barHeight, 10, 10);
                g.setColor(col.darker());
                g.drawRoundRect(barX, y + (rowHeight - barHeight) / 2, barW, barHeight, 10, 10);

                // record bar rectangle for hover
                Rectangle rect = new Rectangle(barX, y + (rowHeight - barHeight) / 2, barW, barHeight);
                barInfos.add(new BarInfo(rect, start, end, t, col));

                // highlight if hovered
                if (hoveredIndex == barInfos.size() - 1) {
                    Stroke prev = g.getStroke();
                    g.setStroke(new BasicStroke(3));
                    g.setColor(Color.BLACK);
                    g.drawRoundRect(barX, y + (rowHeight - barHeight) / 2, barW, barHeight, 10, 10);
                    g.setStroke(prev);
                }

                g.setColor(Color.DARK_GRAY);
                String sTime = timeFormatter.format(start);
                String eTime = timeFormatter.format(end);
                int sw = fm.stringWidth(sTime);
                int ew = fm.stringWidth(eTime);
                if (barW < TIME_INLINE_THRESHOLD) {
                    int sx = Math.max(10, barX - sw - 8);
                    int ex = Math.min(getWidth() - ew - 10, barX + barW + 8);
                    g.drawString(sTime, sx, y + rowHeight - 8);
                    g.drawString(eTime, ex, y + rowHeight - 8);
                } else {
                    g.drawString(sTime, xStartRaw + 4, y + rowHeight - 8);
                    g.drawString(eTime, xEndRaw - ew - 4, y + rowHeight - 8);
                }

                y += rowHeight;
                idx++;
            }
        }
    }
}
