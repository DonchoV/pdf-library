package library;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.apache.pdfbox.contentstream.operator.state.Save;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.image.BufferedImage;
import java.awt.image.LookupOp;
import java.awt.image.ShortLookupTable;
import java.awt.print.Book;
import java.io.File;
import java.util.List;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class PDFLibraryApp extends Application {

    // ─────────────────────────────────────────────────────────────
    //  ADD YOUR PDF FILES HERE
    //  new BookEntry("Display Title", "C:/path/to/file.pdf", "#hexColor")
    // ─────────────────────────────────────────────────────────────
    private static final List<BookEntry> BOOKS = List.of(
        new BookEntry("Atomic Habits",   "src/books/atomic_habits.pdf",   "#8B2635", 0),
        new BookEntry("Second Volume",   "/path/to/second.pdf",  "#1B4F72", 0),
        new BookEntry("Third Document",  "/path/to/third.pdf",   "#196F3D", 0),
        new BookEntry("Fourth Title",    "/path/to/fourth.pdf",  "#7D3C98", 0),
        new BookEntry("Fifth Entry",     "/path/to/fifth.pdf",   "#B7472A", 0)
    );
    // ─────────────────────────────────────────────────────────────
    private final Map<String, Integer> lastPages =new HashMap<>();
    private final Path SAVE_FILE = Path.of(
            System.getenv("USERPROFILE"), ".pdf-library", "lastread.properties"
    );
    private void loadLastPages() {
        if (!Files.exists(SAVE_FILE)) return;
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(SAVE_FILE)) {
            props.load(in);
            for (String key : props.stringPropertyNames()) {
                try { lastPages.put(key, Integer.parseInt(props.getProperty(key))); }
                catch (NumberFormatException ignored) {}
            }
        } catch (IOException ignored) {}
    }

    private void saveLastPage(String filePath, int page) {
        lastPages.put(filePath, page);
        Properties props = new Properties();
        lastPages.forEach((k, v) -> props.setProperty(k, String.valueOf(v)));
        try {
            Files.createDirectories(SAVE_FILE.getParent());
            try (OutputStream out = Files.newOutputStream(SAVE_FILE)) {
                props.store(out, "PDF Library - Last Read Pages");
            }
        } catch (IOException ignored) {}
    }

    private int getLastPage(String filePath) {
        return lastPages.getOrDefault(filePath, 0);
    }

    record BookEntry(String title, String path, String color, int last_read) {}

    enum PdfTheme {
        LIGHT("☀  Light"),
        DARK ("🌙  Dark"),
        SEPIA("📜  Sepia");
        final String label;
        PdfTheme(String label) { this.label = label; }
    }

    // ── Entry ─────────────────────────────────────────────────────

    @Override
    public void start(Stage stage) {
        loadLastPages();
        stage.setTitle("My Library");
        stage.setWidth(960);
        stage.setHeight(680);
        showLibrary(stage);
        stage.show();

    }

    // ── Library view ──────────────────────────────────────────────

    private void showLibrary(Stage stage) {
        Label heading = new Label("My Library");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        heading.setTextFill(Color.web("#F0E6D3"));

        Label sub = new Label(BOOKS.size() + (BOOKS.size() == 1 ? " volume" : " volumes"));
        sub.setFont(Font.font("Arial", 11));
        sub.setTextFill(Color.web("#6B5438"));

        VBox titleBox = new VBox(3, heading, sub);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button fsBtn = buildFsBtn(stage);

        HBox header = new HBox(12, titleBox, headerSpacer, fsBtn);
        header.setPadding(new Insets(20, 28, 18, 28));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("""
            -fx-background-color: #141009;
            -fx-border-color: #2A1E12;
            -fx-border-width: 0 0 1 0;
            """);

        FlowPane grid = new FlowPane();
        grid.setHgap(22);
        grid.setVgap(22);
        grid.setPadding(new Insets(32, 28, 32, 28));
        grid.setStyle("-fx-background-color: #0E0C09;");

        for (BookEntry book : BOOKS) {
            grid.getChildren().add(buildCard(book, stage));
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0E0C09; -fx-background-color: #0E0C09;");

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(scroll);
        root.setStyle("-fx-background-color: #0E0C09;");

        Scene libraryScene = new Scene(root, stage.getWidth(), stage.getHeight());
        libraryScene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11) stage.setFullScreen(!stage.isFullScreen());
        });
        stage.setScene(libraryScene);
    }

    private HBox buildCard(BookEntry book, Stage stage) {
        Rectangle spine = new Rectangle(13, 210);
        spine.setFill(Color.web(book.color()));
        spine.setArcWidth(8);
        spine.setArcHeight(8);

        Label icon = new Label("📄");
        icon.setFont(Font.font(22));

        Label titleLbl = new Label(book.title());
        titleLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 12));
        titleLbl.setTextFill(Color.web("#E8D8C0"));
        titleLbl.setWrapText(true);
        titleLbl.setMaxWidth(118);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        File f = new File(book.path());
        String sizeText = f.exists() ? formatBytes(f.length()) : "⚠ file not found";
        Label sizeLbl = new Label(sizeText);
        sizeLbl.setFont(Font.font("Arial", 10));
        sizeLbl.setTextFill(f.exists() ? Color.web("#7A6348") : Color.web("#8B2635"));

        VBox cover = new VBox(10, icon, titleLbl, spacer, sizeLbl);
        cover.setPadding(new Insets(14, 12, 14, 12));
        cover.setPrefWidth(140);
        cover.setPrefHeight(210);
        cover.setStyle("""
            -fx-background-color: #1C1409;
            -fx-border-color: #2A1E12;
            -fx-border-width: 1 1 1 0;
            -fx-background-radius: 0 8 8 0;
            -fx-border-radius: 0 8 8 0;
            """);

        HBox card = new HBox(spine, cover);
        String shadowNormal = "-fx-cursor: hand; -fx-effect: dropshadow(gaussian,rgba(0,0,0,0.55),14,0,4,6);";
        String shadowHover  = "-fx-cursor: hand; -fx-effect: dropshadow(gaussian,rgba(0,0,0,0.75),28,0,0,12); -fx-translate-y: -6;";
        card.setStyle(shadowNormal);
        card.setOnMouseEntered(e -> card.setStyle(shadowHover));
        card.setOnMouseExited(e  -> card.setStyle(shadowNormal));
        card.setOnMouseClicked(e -> openViewer(book, stage));

        return card;
    }

    // ── Viewer ────────────────────────────────────────────────────

    private void openViewer(BookEntry book, Stage stage) {
        File pdfFile = new File(book.path());
        if (!pdfFile.exists()) {
            alert("File not found", "Could not locate:\n" + book.path());
            return;
        }

        PdfTheme[]   themeRef = { PdfTheme.LIGHT };
        PDDocument[] docRef   = { null };
        PDFRenderer[] rendRef = { null };
        int[] page  = { getLastPage(book.path) };
        int[] total = { 0 };
        if(page[0] >= total[0]) page[0] = 0;



        try {
            PDDocument doc = PDDocument.load(pdfFile);
            docRef[0]  = doc;
            rendRef[0] = new PDFRenderer(doc);
            total[0]   = doc.getNumberOfPages();
        } catch (Exception ex) {
            alert("Cannot open PDF", ex.getMessage());
            return;
        }

        // ── PDF display
        ImageView imgView = new ImageView();
        imgView.setPreserveRatio(true);
        imgView.setFitWidth(820);

        VBox imgWrapper = new VBox(imgView);
        imgWrapper.setAlignment(Pos.TOP_CENTER);
        imgWrapper.setPadding(new Insets(16));

        ScrollPane pdfScroll = new ScrollPane(imgWrapper);
        pdfScroll.setFitToWidth(true);
        pdfScroll.setStyle("-fx-background: #2a2a2a; -fx-background-color: #2a2a2a;");

        // ── Render task (background thread)
        Runnable render = () -> {
            try {
                BufferedImage raw    = rendRef[0].renderImageWithDPI(page[0], 144);
                BufferedImage themed = applyTheme(raw, themeRef[0]);
                Image fxImg          = toFxImage(themed);
                Platform.runLater(() -> {
                    imgView.setImage(fxImg);
                    pdfScroll.setVvalue(0);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> alert("Render error", ex.getMessage()));
            }
        };

        // ── Back button
        Button backBtn = new Button("← Library");
        backBtn.setStyle(btnStyle());
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(btnHover()));
        backBtn.setOnMouseExited(e  -> backBtn.setStyle(btnStyle()));
        backBtn.setOnAction(e -> {saveLastPage(book.path(), page[0]);
        showLibrary(stage);});


        // ── Spine accent + title
        Rectangle accent = new Rectangle(8, 22, Color.web(book.color()));
        accent.setArcWidth(4);
        accent.setArcHeight(4);

        Label viewerTitle = new Label(book.title());
        viewerTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        viewerTitle.setTextFill(Color.web("#D4C0A0"));

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        // ── Page navigation
        Label pageLabel = new Label("Page 1 / " + total[0]);
        pageLabel.setFont(Font.font("Arial", 12));
        pageLabel.setTextFill(Color.web("#8A7050"));
        pageLabel.setMinWidth(90);
        pageLabel.setAlignment(Pos.CENTER);
        Button prevBtn = new Button("‹ Prev");
        Button nextBtn = new Button("Next ›");
        for (Button b : new Button[]{ prevBtn, nextBtn }) {
            b.setStyle(btnStyle());
            b.setOnMouseEntered(e -> b.setStyle(btnHover()));
            b.setOnMouseExited(e  -> b.setStyle(btnStyle()));
        }
        prevBtn.setOnAction(e -> {
            if (page[0] > 0) {
                page[0]--;
                pageLabel.setText("Page " + (page[0] + 1) + " / " + total[0]);
                new Thread(render).start();
                saveLastPage(book.path(), page[0]);
                showLibrary(stage);
            }
        });
        nextBtn.setOnAction(e -> {
            if (page[0] < total[0] - 1) {
                page[0]++;
                pageLabel.setText("Page " + (page[0] + 1) + " / " + total[0]);
                new Thread(render).start();
                page[0]++;
                saveLastPage(book.path(), page[0]);
            }
        });

        HBox navBox = new HBox(8, prevBtn, pageLabel, nextBtn);
        navBox.setAlignment(Pos.CENTER);

        // ── Theme toggle
        ToggleGroup tg = new ToggleGroup();
        HBox themeBar = new HBox(3);
        themeBar.setStyle("""
            -fx-background-color: #0E0C09;
            -fx-border-color: #2A1E12;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 3;
            """);
        themeBar.setAlignment(Pos.CENTER);

        for (PdfTheme t : PdfTheme.values()) {
            ToggleButton tb = new ToggleButton(t.label);
            tb.setToggleGroup(tg);
            tb.setSelected(t == PdfTheme.LIGHT);
            tb.setStyle(toggleStyle(t == PdfTheme.LIGHT));
            tb.selectedProperty().addListener((obs, oldVal, selected) -> {
                tb.setStyle(toggleStyle(selected));
                if (selected) {
                    themeRef[0] = t;
                    new Thread(render).start();
                }
            });
            themeBar.getChildren().add(tb);
        }

        // ── Top bar
        Button viewerFsBtn = buildFsBtn(stage);
        HBox topBar = new HBox(12, backBtn, accent, viewerTitle, leftSpacer, navBox, themeBar, viewerFsBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 16, 10, 16));
        topBar.setStyle("""
            -fx-background-color: #141009;
            -fx-border-color: #2A1E12;
            -fx-border-width: 0 0 1 0;
            """);

        backBtn.setOnAction(e -> {
            try { if (docRef[0] != null) docRef[0].close(); } catch (Exception ignored) {}
            showLibrary(stage);
        });

        BorderPane viewerRoot = new BorderPane();
        viewerRoot.setTop(topBar);
        viewerRoot.setCenter(pdfScroll);
        viewerRoot.setStyle("-fx-background-color: #0E0C09;");

        Scene viewerScene = new Scene(viewerRoot, stage.getWidth(), stage.getHeight());
        viewerScene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F11) stage.setFullScreen(!stage.isFullScreen());
        });
        stage.setScene(viewerScene);
        new Thread(render).start();
    }

    // ── Theme filters ─────────────────────────────────────────────

    private BufferedImage applyTheme(BufferedImage src, PdfTheme theme) {
        return switch (theme) {
            case LIGHT -> src;
            case DARK  -> invertImage(src);
            case SEPIA -> sepiaImage(src);
        };
    }

    /** Fast pixel invert via LookupOp — O(256) setup, not O(pixels) */
    private BufferedImage invertImage(BufferedImage src) {
        short[] table = new short[256];
        for (int i = 0; i < 256; i++) table[i] = (short)(255 - i);
        LookupOp op = new LookupOp(new ShortLookupTable(0, table), null);
        BufferedImage dst = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        op.filter(src, dst);
        return dst;
    }

    /** Classic sepia colour-matrix transform */
    private BufferedImage sepiaImage(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        int[] pixels = src.getRGB(0, 0, w, h, null, 0, w);
        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int r = (p >> 16) & 0xFF, g = (p >> 8) & 0xFF, b = p & 0xFF;
            int nr = Math.min(255, (int)(r * 0.393 + g * 0.769 + b * 0.189));
            int ng = Math.min(255, (int)(r * 0.349 + g * 0.686 + b * 0.168));
            int nb = Math.min(255, (int)(r * 0.272 + g * 0.534 + b * 0.131));
            pixels[i] = (0xFF << 24) | (nr << 16) | (ng << 8) | nb;
        }
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        dst.setRGB(0, 0, w, h, pixels, 0, w);
        return dst;
    }

    /** Bulk pixel copy — much faster than per-pixel setArgb */
    private Image toFxImage(BufferedImage bi) {
        BufferedImage argb;
        if (bi.getType() == BufferedImage.TYPE_INT_ARGB) {
            argb = bi;
        } else {
            argb = new BufferedImage(bi.getWidth(), bi.getHeight(), BufferedImage.TYPE_INT_ARGB);
            argb.getGraphics().drawImage(bi, 0, 0, null);
        }
        int[] pixels = argb.getRGB(0, 0, argb.getWidth(), argb.getHeight(), null, 0, argb.getWidth());
        WritableImage wi = new WritableImage(argb.getWidth(), argb.getHeight());
        wi.getPixelWriter().setPixels(
            0, 0, argb.getWidth(), argb.getHeight(),
            PixelFormat.getIntArgbInstance(), pixels, 0, argb.getWidth()
        );
        return wi;
    }

    // ── Helpers ───────────────────────────────────────────────────

    private String formatBytes(long b) {
        return b < 1_048_576
            ? (b / 1024) + " KB"
            : String.format("%.1f MB", b / 1_048_576.0);
    }

    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle(title);
        a.showAndWait();
    }

    private String btnStyle() {
        return """
            -fx-background-color: transparent;
            -fx-border-color: #2A1E12;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-text-fill: #8A7050;
            -fx-font-size: 13;
            -fx-cursor: hand;
            -fx-padding: 6 12;
            """;
    }

    private String btnHover() {
        return """
            -fx-background-color: #1C1409;
            -fx-border-color: #3D2B1A;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-text-fill: #C4A060;
            -fx-font-size: 13;
            -fx-cursor: hand;
            -fx-padding: 6 12;
            """;
    }

    private String toggleStyle(boolean selected) {
        return selected ? """
            -fx-background-color: #2A1E12;
            -fx-border-color: #3D2B1A;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-text-fill: #E8C890;
            -fx-font-size: 12;
            -fx-cursor: hand;
            -fx-padding: 5 11;
            """ : """
            -fx-background-color: transparent;
            -fx-border-color: transparent;
            -fx-text-fill: #6B5438;
            -fx-font-size: 12;
            -fx-cursor: hand;
            -fx-padding: 5 11;
            """;
    }

    // ── Fullscreen ────────────────────────────────────────────────

    /** Builds a toggle button that enters/exits fullscreen and stays in sync. */
    private Button buildFsBtn(Stage stage) {
        Button btn = new Button(stage.isFullScreen() ? "⊡  Exit Full" : "⛶  Fullscreen");
        btn.setStyle(btnStyle());
        btn.setOnMouseEntered(e -> btn.setStyle(btnHover()));
        btn.setOnMouseExited(e  -> btn.setStyle(btnStyle()));

        // Keep label in sync when toggled via F11 or OS gestures
        stage.fullScreenProperty().addListener((obs, oldVal, isFs) ->
            btn.setText(isFs ? "⊡  Exit Full" : "⛶  Fullscreen")
        );

        btn.setOnAction(e -> stage.setFullScreen(!stage.isFullScreen()));
        return btn;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
