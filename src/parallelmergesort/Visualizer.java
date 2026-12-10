package parallelmergesort;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Visualizer extends JFrame {

    private JTextField input =
            new JTextField("8, 3, 5, 1, 9, 2");

    private JComboBox<String> choice =
            new JComboBox<>(new String[]{"Sequential", "Parallel"});

    private JButton start = new JButton("Start");
    private JButton pause = new JButton("Pause");
    private JButton reset = new JButton("Reset");

    private JLabel status =
            new JLabel("Enter array and press Start");

    private Board board = new Board();

    private javax.swing.Timer timer;

    private SwingWorker<Void, Void> worker;

    private RunState currentRun;

    public Visualizer() {

        setTitle("Merge Sort Visualizer");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new FlowLayout());

        top.add(new JLabel("Array:"));

        input.setColumns(20);
        top.add(input);

        top.add(choice);
        top.add(start);
        top.add(pause);
        top.add(reset);

        add(top, BorderLayout.NORTH);

        add(new JScrollPane(board), BorderLayout.CENTER);

        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setFont(new Font("Arial", Font.BOLD, 16));
        status.setBorder(
                BorderFactory.createEmptyBorder(10, 5, 10, 5)
        );

        add(status, BorderLayout.SOUTH);

        pause.setEnabled(false);

        start.addActionListener(e -> startSorting());
        pause.addActionListener(e -> pauseSorting());
        reset.addActionListener(e -> resetVisualizer());
    }

    private void startSorting() {

        try {

            String text = input.getText().trim();

            if (text.isEmpty()) {
                throw new NumberFormatException();
            }

            String[] parts = text.split("[,\\s]+");

            int[] array = new int[parts.length];

            for (int i = 0; i < parts.length; i++) {
                array[i] = Integer.parseInt(parts[i]);
            }

            input.setEnabled(false);
            choice.setEnabled(false);
            start.setEnabled(false);
            pause.setEnabled(false);

            board.prepare(array);

            RunState run = new RunState();
            currentRun = run;

            int[] data = array.clone();

            status.setText("Starting Merge Sort...");

            worker = new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() {

                    SortStepListener listener =
                            (a, l, m, r, p, type) -> {

                        if (!run.active) return;

                        // Wait while the visualizer is paused
                        while (run.paused && run.active) {
                            sleepQuietly(50);
                        }

                        if (!run.active) return;

                        // Save the actual algorithm step
                        run.queue.offer(
                                new Step(
                                        a.clone(),
                                        l, m, r, p, type
                                )
                        );

                        // Each executing thread waits independently
                        sleepQuietly(1500);
                    };

                    try {

                        if (choice.getSelectedIndex() == 0) {

                            new SequentialMergeSort()
                                    .sortWithSteps(data, listener);

                        } else {

                            ParallelMergeSort sorter =
                                    new ParallelMergeSort(
                                            4,
                                            Runtime.getRuntime()
                                                    .availableProcessors()
                                    );

                            try {

                                sorter.sortWithSteps(
                                        data, listener
                                );

                            } finally {

                                sorter.shutdown();
                            }
                        }

                        run.finalArray = data.clone();

                    } catch (Exception ex) {

                        ex.printStackTrace();

                    }

                    return null;
                }

                @Override
                protected void done() {

                    run.done = true;
                }
            };

            // Display events while the algorithms are running
            timer = new javax.swing.Timer(
                    100,
                    e -> processSteps(run)
            );

            timer.start();

            worker.execute();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numbers separated by commas."
            );
        }
    }

    private void processSteps(RunState run) {

        if (run != currentRun || !run.active) return;

        Step step;

        // Process all events currently available.
        // Events from both parallel branches can be displayed together.
        while ((step = run.queue.poll()) != null) {

            board.showStep(step);

            switch (step.type) {

                case "DIVIDE":
                    status.setText(
                            "DIVIDE: Splitting the array"
                    );
                    break;

                case "MERGE":
                    status.setText(
                            "MERGE: Combining sorted parts"
                    );
                    break;

                case "WRITE":
                    status.setText(
                            "WRITE: Placing " +
                            step.array[step.position] +
                            " in its correct position"
                    );
                    break;
            }
        }

        // Finish only after the algorithm is done
        // and all its events have been displayed.
        if (run.done && run.queue.isEmpty()) {

            timer.stop();

            board.finish(run.finalArray);

            status.setText("Sorting Completed!");

            pause.setEnabled(false);

            input.setEnabled(true);
            choice.setEnabled(true);
            start.setEnabled(true);

            pause.setText("Pause");
        }
    }

    private void pauseSorting() {

        if (currentRun == null || !currentRun.active) {
            return;
        }

        if (!currentRun.paused) {

            currentRun.paused = true;

            if (timer != null) {
                timer.stop();
            }

            pause.setText("Resume");

        } else {

            currentRun.paused = false;

            if (timer != null) {
                timer.start();
            }

            pause.setText("Pause");
        }
    }

    private void resetVisualizer() {

        if (currentRun != null) {
            currentRun.active = false;
        }

        if (timer != null) {
            timer.stop();
        }

        if (worker != null && !worker.isDone()) {
            worker.cancel(true);
        }

        currentRun = null;

        board.clear();

        input.setEnabled(true);
        choice.setEnabled(true);
        start.setEnabled(true);
        pause.setEnabled(false);

        pause.setText("Pause");

        status.setText("Enter array and press Start");
    }

    private void sleepQuietly(long milliseconds) {

        try {

            Thread.sleep(milliseconds);

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();
        }
    }

    private static class RunState {

        ConcurrentLinkedQueue<Step> queue =
                new ConcurrentLinkedQueue<>();

        volatile boolean active = true;
        volatile boolean paused = false;
        volatile boolean done = false;

        volatile int[] finalArray;
    }

    private static class Step {

        int[] array;

        int left, mid, right, position;

        String type;

        Step(int[] array, int left, int mid,
             int right, int position, String type) {

            this.array = array;
            this.left = left;
            this.mid = mid;
            this.right = right;
            this.position = position;
            this.type = type;
        }
    }

    private class Board extends JPanel {

        private Node root;
        private Node active;

        private boolean finished = false;

        private static final int BOX = 48;
        private static final int GAP = 8;
        private static final int ROW = 145;

        Board() {
            setBackground(Color.WHITE);
        }

        void prepare(int[] array) {

            root = buildTree(
                    0, array.length - 1, 0
            );

            root.visible = true;
            root.values = array.clone();

            finished = false;
            active = null;

            setPreferredSize(new Dimension(
                    Math.max(950, array.length * 60 + 100),
                    (root.depth + 1) * ROW + 100
            ));

            revalidate();
            repaint();
        }

        private Node buildTree(
                int left, int right, int depth) {

            Node node = new Node(
                    left, right, depth
            );

            if (left < right) {

                int mid = left + (right - left) / 2;

                node.leftChild = buildTree(
                        left, mid, depth + 1
                );

                node.rightChild = buildTree(
                        mid + 1, right, depth + 1
                );
            }

            return node;
        }

        void showStep(Step step) {

            if (root == null) return;

            Node node = findNode(
                    root, step.left, step.right
            );

            if (node == null) return;

            active = node;

            node.lastType = step.type;
            node.activePosition = step.position;

            node.visible = true;
            node.values = step.array.clone();

            if (step.type.equals("DIVIDE")) {

                if (node.leftChild != null) {

                    node.leftChild.visible = true;
                    node.leftChild.values = step.array.clone();

                    node.rightChild.visible = true;
                    node.rightChild.values = step.array.clone();
                }
            }

            repaint();
        }

        private Node findNode(
                Node node, int left, int right) {

            if (node == null) return null;

            if (node.left == left && node.right == right) {
                return node;
            }

            Node result = findNode(
                    node.leftChild, left, right
            );

            if (result != null) return result;

            return findNode(
                    node.rightChild, left, right
            );
        }

        void finish(int[] sortedArray) {

            if (root != null && sortedArray != null) {
                root.values = sortedArray.clone();
            }

            finished = true;
            active = null;

            repaint();
        }

        void clear() {

            root = null;
            active = null;
            finished = false;

            setPreferredSize(new Dimension(950, 500));

            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (root == null) return;

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setFont(
                    new Font("Arial", Font.BOLD, 14)
            );

            drawNode(g2, root);
        }

        private void drawNode(
                Graphics2D g2, Node node) {

            if (node == null) return;

            int center = getXPosition(
                    (node.left + node.right) / 2.0
            );

            int y = 35 + node.depth * ROW;

            if (node.visible && node.values != null) {

                for (int i = node.left;
                     i <= node.right; i++) {

                    int x = getXPosition(i);

                    if (finished && node == root) {

                        g2.setColor(
                                new Color(150, 220, 160)
                        );

                    } else if (
                            node.lastType.equals("WRITE")
                            && i == node.activePosition) {

                        g2.setColor(
                                new Color(255, 170, 80)
                        );

                    } else if (
                            node.lastType.equals("DIVIDE")) {

                        g2.setColor(
                                new Color(120, 190, 255)
                        );

                    } else if (
                            node.lastType.equals("MERGE")) {

                        g2.setColor(
                                new Color(190, 150, 240)
                        );

                    } else {

                        g2.setColor(
                                new Color(225, 235, 245)
                        );
                    }

                    g2.fillRoundRect(
                            x - BOX / 2,
                            y,
                            BOX,
                            38,
                            10,
                            10
                    );

                    g2.setColor(Color.DARK_GRAY);

                    g2.drawRoundRect(
                            x - BOX / 2,
                            y,
                            BOX,
                            38,
                            10,
                            10
                    );

                    String value =
                            String.valueOf(node.values[i]);

                    FontMetrics fm = g2.getFontMetrics();

                    g2.drawString(
                            value,
                            x - fm.stringWidth(value) / 2,
                            y + 24
                    );
                }
            }

            if (node.leftChild != null) {

                int childY =
                        35 + (node.depth + 1) * ROW;

                g2.setColor(Color.GRAY);

                if (node.leftChild.visible) {

                    g2.drawLine(
                            center,
                            y + 40,
                            getXPosition(
                                    (node.leftChild.left +
                                     node.leftChild.right) / 2.0
                            ),
                            childY - 5
                    );
                }

                if (node.rightChild.visible) {

                    g2.drawLine(
                            center,
                            y + 40,
                            getXPosition(
                                    (node.rightChild.left +
                                     node.rightChild.right) / 2.0
                            ),
                            childY - 5
                    );
                }

                drawNode(g2, node.leftChild);
                drawNode(g2, node.rightChild);
            }
        }

        private int getXPosition(double index) {

            return 70 +
                    (int) (index * (BOX + GAP)) +
                    BOX / 2;
        }
    }

    private static class Node {

        int left, right, depth;

        int[] values;

        int activePosition = -1;

        String lastType = "";

        boolean visible = false;

        Node leftChild;
        Node rightChild;

        Node(int left, int right, int depth) {

            this.left = left;
            this.right = right;
            this.depth = depth;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new Visualizer().setVisible(true);

        });
    }
}
