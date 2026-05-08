import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {
    // Mengatur ukuran layar permainan.
    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;

    // Mengatur ukuran satu unit elemen permainan, seperti ukuran satu blok ular.
    static final int UNIT_SIZE = 25;

    // Menghitung total unit dalam satu layar dengan membagi luas layar dengan
    // UNIT_SIZE.
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / UNIT_SIZE;

    // Menentukan waktu jeda (dalam milidetik) antara setiap iterasi permainan.
    static final int DELAY = 75;

    // Array yang menyimpan posisi elemen-elemen permainan, seperti koordinat x dan
    // y dari kepala dan badan ular.
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];

    // Jumlah bagian tubuh ular yang akan dimulai dengan nilai 6.
    int bodyParts = 6;

    // umlah apel yang dimakan oleh ular, dimulai dengan nilai 0.
    int applesEaten;

    // Koordinat x dan y dari apel yang muncul di layar.
    int appleX;
    int appleY;

    // Karakter yang menyimpan arah gerakan ular (atas, bawah, kiri, kanan).
    char direction = 'R';

    // Menyimpan status permainan, apakah permainan sedang berjalan atau sudah
    // berakhir.
    boolean running = false;

    // Objek javax.swing.Timer yang digunakan untuk menggerakkan permainan secara
    // otomatis pada interval tertentu.
    Timer timer;

    // Objek java.util.Random digunakan untuk menghasilkan nilai acak, misalnya
    // untuk warna badan ular.
    Random random;

    GamePanel() {
        // Menginisialisasi variabel random
        random = new Random();

        // Mengatur preferensi dimensi panel
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));

        // Mengatur warna background
        this.setBackground(Color.black);

        // Mengatur fokus pada panel sehingga dapat menangkap input dari pengguna
        this.setFocusable(true);

        // Menambahkan KeyListener (MyKeyAdapter) untuk menangkap input dari pengguna.
        this.addKeyListener(new MyKeyAdapter());

        // Memulai permainan dengan memanggil metode startGame().
        startGame();
    }

    public void startGame() {
        // menyiapkan permainan dengan menentukan lokasi apel awal
        newApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        // Jika permainan sedang berjalan, maka ular dan apel akan digambar di layar
        // dengan menggunakan metode draw().
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // untuk memeriksa apakah permainan sedang berjalan atau telah berakhir.
        if (running) {

            g.setColor(Color.red);

            // representasi visual dari apel
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // jumlah bagian tubuh ular
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(Color.green);
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
                // bagian tubuh ular lainnya.
                else {
                    g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
            }
            g.setColor(Color.red);
            g.setFont(new Font("Ink Free", Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2,
                    g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }

    public void newApple() {
        // Menempatkan apel baru secara acak di dalam area layar.
        appleX = random.nextInt((int) (SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        appleY = random.nextInt((int) (SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }

    public void move() {
        // Menggerakkan ular
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }

    public void checkApple() {
        // memeriksa apakah kepala ular sudah memakan apel atau tidak
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }

    public void checkCollisions() {
        // Memeriksa apakah terjadi tabrakan antara kepala ular dan badan ular atau
        // dinding layar.
        // periksa apakah kepala bertabrakan dengan tubuh
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
            }
        }
        // periksa apakah kepala menyentuh batas kiri
        if (x[0] < 0) {
            running = false;
        }
        // periksa apakah kepala menyentuh batas kanan
        if (x[0] >= SCREEN_WIDTH) {
            running = false;
        }
        // periksa apakah kepala menyentuh batas atas
        if (y[0] < 0) {
            running = false;
        }
        // periksa apakah kepala menyentuh batas bawah
        if (y[0] >= SCREEN_WIDTH) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    public void gameOver(Graphics g) {
        // Skor
        g.setColor(Color.red);
        g.setFont(new Font("Ink Free", Font.BOLD, 40));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics1.stringWidth("Score: " + applesEaten)) / 2,
                g.getFont().getSize());
        // Tulisan GAMEOVER
        g.setColor(Color.red);
        g.setFont(new Font("Ink Free", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("GameOver", (SCREEN_WIDTH - metrics2.stringWidth("GameOver")) / 2, SCREEN_HEIGHT / 2);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // untuk melakukan sub metode yang dibuat secara otomatis
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        // Mengubah arah ular sesuai dengan tombol yang ditekan
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') {
                        direction = 'D';
                    }
                    break;
             }
        }
    }
}