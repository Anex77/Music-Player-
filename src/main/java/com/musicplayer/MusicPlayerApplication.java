package com.musicplayer;

import com.musicplayer.database.SongDAO;
import com.musicplayer.database.AdminDAO;
import com.musicplayer.database.DatabaseMigrator;
import com.musicplayer.database.LikedSongsDAO;
import com.musicplayer.database.PlaylistDAO;
import com.musicplayer.database.RecentlyPlayedDAO;
import com.musicplayer.datastructures.DoublyLinkedPlaylist;
import com.musicplayer.datastructures.ExpressionValidator;
import com.musicplayer.datastructures.LikedSongsList;
import com.musicplayer.datastructures.PlayNextQueue;
import com.musicplayer.datastructures.RecentlyPlayedStack;
import com.musicplayer.datastructures.SongGraph;
import com.musicplayer.datastructures.SongBST;
import com.musicplayer.model.Song;
import com.musicplayer.model.PlaylistRecord;
import com.musicplayer.model.PlaylistAddResult;
import com.musicplayer.model.UserAccount;
import com.musicplayer.model.UserSession;
import com.musicplayer.model.UserSummary;
import com.musicplayer.model.RecentlyPlayedEntry;
import com.musicplayer.services.GreedyPlaylistBuilder;
import com.musicplayer.services.ArtworkService;
import com.musicplayer.services.SongLibrary;
import com.musicplayer.services.AuthenticationService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Slider;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Objects;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.sql.SQLException;
import java.util.prefs.Preferences;

public class MusicPlayerApplication extends Application {

    private final ObservableList<Song> librarySongs = FXCollections.observableArrayList();
    private final ObservableList<Song> filteredSongs = FXCollections.observableArrayList();
    private final ObservableList<Song> playlistSongs = FXCollections.observableArrayList();
    private final ObservableList<Song> likedSongs = FXCollections.observableArrayList();
    private final ObservableList<Song> queuedSongs = FXCollections.observableArrayList();
    private final ObservableList<Song> recentlyPlayedSongs = FXCollections.observableArrayList();
    private final ObservableList<RecentlyPlayedEntry> recentEntries = FXCollections.observableArrayList();
    private final ObservableList<Song> algorithmResultSongs = FXCollections.observableArrayList();
    private final ObservableList<PlaylistRecord> savedPlaylists = FXCollections.observableArrayList();
    private final ObservableList<PlaylistRecord> publicPlaylists = FXCollections.observableArrayList();
    private final ObservableList<UserSummary> userSummaries = FXCollections.observableArrayList();
    private List<Song> greedyPlaylistSelection = List.of();
    private Map<Integer, Integer> playlistSongCounts = Map.of();
    private Map<Integer, Integer> publicPlaylistSongCounts = Map.of();
    private Map<Integer, Song> playlistCoverSongs = Map.of();

    private SongLibrary library;
    private SongBST songBST;
    private SongGraph songGraph;
    private final PlaylistDAO playlistDAO = new PlaylistDAO();
    private final LikedSongsDAO likedSongsDAO = new LikedSongsDAO();
    private final AdminDAO adminDAO = new AdminDAO();
    private final RecentlyPlayedDAO recentlyPlayedDAO = new RecentlyPlayedDAO();
    private final AuthenticationService authenticationService = new AuthenticationService();
    private final ArtworkService artworkService = new ArtworkService();
    private Integer activeUserId;
    private UserSession activeSession;
    private PlaylistRecord activePlaylist;
    private Song currentSong;
    private DoublyLinkedPlaylist playlist;
    private PlayNextQueue playNextQueue;
    private RecentlyPlayedStack recentlyPlayedStack;
    private LikedSongsList likedSongsList;

    private TableView<Song> songTable;
    private TableView<UserSummary> userTable;
    private TableView<RecentlyPlayedEntry> historyTable;
    private TextField searchField;
    private ComboBox<String> algorithmSelector;
    private ComboBox<PlaylistRecord> playlistSelector;
    private TextField algorithmInput;
    private Button useGreedyPlanButton;
    private Label sectionTitle;
    private Label sectionDescription;
    private Label trackCount;
    private ScrollPane pageScroll;
    private Label algorithmResultLabel;
    private Label currentTrackTitle;
    private Label currentTrackDetails;
    private Label statusLabel;
    private FlowPane actionBar;
    private VBox pageContent;
    private VBox pageHeader;
    private HBox dashboardStatsCards;
    private VBox queuePreview;
    private ImageView nowPlayingArtwork;
    private ImageView bottomArtwork;
    private Label nowPlayingTitle;
    private Label nowPlayingArtist;
    private Label nowPlayingDuration;
    private Label bottomTrackTitle;
    private Label bottomTrackArtist;
    private Button nowLikeButton;
    private Button bottomLikeButton;
    private final Map<String, Button> navigationButtons = new LinkedHashMap<>();
    private final Map<String, Label> dashboardStatValues = new LinkedHashMap<>();
    private String activeView = "Home";
    private Stage primaryStage;
    private Label adminStatsLabel;
    private Label authMessage;
    private StackPane authRoot;
    private StackPane authPanelHost;
    private ImageView authBackgroundView;
    private ScrollPane authPanelScroll;
    private Scene authScene;
    private Timeline featuredCarouselTimeline;
    private int featuredPlaylistIndex;
    private ImageView featuredArtwork;
    private Button featuredExploreTarget;
    private FadeTransition featuredFadeTransition;
    private int featuredSlideGeneration;
    private Slider volumeSlider;
    private Button volumeIcon;
    private Label volumePercent;
    private double previousVolume = 65;
    private final Preferences volumePreferences =
            Preferences.userNodeForPackage(MusicPlayerApplication.class).node("volume");
    private static final Map<String, String> PUBLIC_PLAYLIST_IMAGES = Map.of(
            "Daily Mix", "Daily Mix Playlist.png",
            "Focus Mode", "Focus Mode Playlist.png",
            "Chill Hits", "Chill Hits Playlist.png",
            "Workout Boost", "Workout Boost Playlist.png",
            "Late Night Vibes", "Late Night Vibes Playlist.png");
    private final Map<String, Image> playlistBannerImages = new LinkedHashMap<>();

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Music Player and Management System");
        stage.setMinWidth(980);
        stage.setMinHeight(650);
        stage.setFullScreenExitHint("Press Esc to exit full screen");
        applyFullscreenDefaults();
        try {
            DatabaseMigrator.migrate();
            showLoginView("");
        } catch (SQLException exception) {
            showLoginView("Database setup failed: " + databaseErrorMessage(exception));
        }
    }

    private void applyFullscreenDefaults() {
        if (primaryStage == null) {
            return;
        }
        primaryStage.setMaximized(true);
        primaryStage.setFullScreen(true);
    }

    @Override
    public void stop() {
        artworkService.close();
    }

    private void openPlayer(UserSession session) throws SQLException {
        activeSession = session;
        activeUserId = session.userId();
        String volumeKey = "user-" + activeUserId + "-volume";
        previousVolume = volumePreferences.getDouble(volumeKey + "-restore", 65);
        double savedVolume = volumePreferences.getDouble(volumeKey, previousVolume);
        if (savedVolume > 0) {
            previousVolume = savedVolume;
        }
        try {
            loadSongs();
        } catch (SQLException exception) {
            clearSessionData();
            throw exception;
        }
        songTable = createSongTable();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-shell");
        root.setLeft(buildSidebar());
        root.setCenter(buildWorkspace());
        root.setRight(buildNowPlayingPanel());
        root.setBottom(buildPlayerBar());
        if (currentSong != null) {
            updateCurrentTrackUI(currentSong);
        }

        Scene scene = new Scene(root, 1480, 900);
        scene.getStylesheets().add(
                getClass().getResource("/com/musicplayer/music-player.css").toExternalForm()
        );
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.K, KeyCombination.CONTROL_DOWN),
                () -> searchField.requestFocus()
        );
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(650);

        primaryStage.setScene(scene);
        showView("Home");
        primaryStage.show();
        applyFullscreenDefaults();
    }

    private void loadSongs() throws SQLException {
        Integer previousSongId = currentSong == null ? null : currentSong.getSongId();
        Integer previousPlaylistId = activePlaylist == null ? null : activePlaylist.playlistId();
        List<Integer> queuedSongIds = playNextQueue == null
                ? List.of()
                : playNextQueue.toList().stream().map(Song::getSongId).toList();
        librarySongs.clear();
        filteredSongs.clear();
        playlistSongs.clear();
        likedSongs.clear();
        queuedSongs.clear();
        recentlyPlayedSongs.clear();
        recentEntries.clear();
        algorithmResultSongs.clear();
        savedPlaylists.clear();
        publicPlaylists.clear();
        playlistSongCounts = Map.of();
        publicPlaylistSongCounts = Map.of();
        playlistCoverSongs = Map.of();
        currentSong = null;
        activePlaylist = null;
        List<Song> loadedSongs = new SongDAO().getAllSongs();
        library = new SongLibrary(Math.max(10, loadedSongs.size()));
        songBST = new SongBST();
        songGraph = new SongGraph(loadedSongs);
        playlist = new DoublyLinkedPlaylist();
        playNextQueue = new PlayNextQueue();
        recentlyPlayedStack = new RecentlyPlayedStack();
        likedSongsList = new LikedSongsList();

        for (Song song : loadedSongs) {
            library.addSong(song);
            songBST.insert(song);
            librarySongs.add(song);
        }

        filteredSongs.setAll(librarySongs);

        for (int songId : queuedSongIds) {
            Song queueSong = songBST.search(songId);
            if (queueSong != null) {
                playNextQueue.enqueue(queueSong);
                queuedSongs.add(queueSong);
            }
        }

        if (activeSession != null) {
            savedPlaylists.setAll(playlistDAO.getPlaylistsForUser(activeSession));
            publicPlaylists.setAll(playlistDAO.getPublicPlaylists());
            playlistSongCounts = playlistDAO.getPlaylistSongCounts(activeSession);
            publicPlaylistSongCounts = playlistDAO.getPublicPlaylistSongCounts();
            playlistCoverSongs = playlistDAO.getPlaylistCoverSongs(activeSession);
            for (Song likedSong : likedSongsDAO.getLikedSongs(activeSession)) {
                Song librarySong = songBST.search(likedSong.getSongId());
                if (librarySong != null) {
                    likedSongsList.likeSong(librarySong);
                    likedSongs.add(librarySong);
                }
            }
            if (!savedPlaylists.isEmpty()) {
                PlaylistRecord playlistToRestore = savedPlaylists.stream()
                        .filter(saved -> previousPlaylistId != null
                                && saved.playlistId() == previousPlaylistId)
                        .findFirst()
                        .orElse(savedPlaylists.get(0));
                loadSavedPlaylist(playlistToRestore);
            }
            try {
                List<RecentlyPlayedEntry> history = recentlyPlayedDAO.getRecentEntries(activeSession, 1000);
                recentEntries.setAll(history);
                recentlyPlayedSongs.setAll(history.stream()
                        .map(RecentlyPlayedEntry::song).toList());
                for (int index = history.size() - 1; index >= 0; index--) {
                    Song librarySong = songBST.search(history.get(index).song().getSongId());
                    if (librarySong != null) {
                        recentlyPlayedStack.push(librarySong);
                    }
                }
                Song restoredSong = previousSongId == null ? null : songBST.search(previousSongId);
                if (restoredSong == null && !history.isEmpty()) {
                    restoredSong = songBST.search(history.get(0).song().getSongId());
                }
                currentSong = restoredSong;
                if (currentSong != null && currentTrackTitle != null) {
                    updateCurrentTrackUI(currentSong);
                } else if (currentSong == null && currentTrackTitle != null) {
                    currentTrackTitle.setText("Nothing selected");
                    currentTrackDetails.setText("Audio playback is not implemented");
                    nowPlayingTitle.setText("Nothing selected");
                    nowPlayingArtist.setText("Choose a song from your library");
                    nowPlayingDuration.setText("Audio playback is not implemented");
                    if (nowPlayingArtwork != null) {
                        nowPlayingArtwork.setImage(null);
                        nowPlayingArtwork.setOpacity(0);
                    }
                    if (bottomArtwork != null) {
                        bottomArtwork.setImage(null);
                        bottomArtwork.setOpacity(0);
                    }
                }
                updateQueuePreview();
            } catch (SQLException exception) {
                showError("Could not load recently played history", exception);
            }
        }
    }

    private void showLoginView(String message) {
        TextField username = new TextField();
        username.setPromptText("Username or email");
        username.getStyleClass().add("auth-input");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.getStyleClass().add("auth-input");
        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Password");
        visiblePassword.getStyleClass().add("auth-input");
        ToggleButton reveal = new ToggleButton("Show");
        reveal.getStyleClass().add("auth-reveal");
        StackPane passwordInput = new StackPane(password, visiblePassword);
        passwordInput.getStyleClass().add("auth-password-wrap");
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);
        reveal.selectedProperty().addListener((observable, oldValue, isVisible) -> {
            if (isVisible) {
                visiblePassword.setText(password.getText());
            } else {
                password.setText(visiblePassword.getText());
            }
            password.setManaged(!isVisible);
            password.setVisible(!isVisible);
            visiblePassword.setManaged(isVisible);
            visiblePassword.setVisible(isVisible);
            reveal.setText(isVisible ? "Hide" : "Show");
        });
        HBox passwordRow = new HBox(8, passwordInput, reveal);
        passwordRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(passwordInput, Priority.ALWAYS);
        authMessage = new Label(message);
        authMessage.getStyleClass().add("auth-message");
        authMessage.setWrapText(true);

        Button loginButton = createButton("Log in", "primary-button", () -> {
            if (username.getText().isBlank()) {
                authMessage.setText("Enter your username or email.");
                username.requestFocus();
                return;
            }
            if (password.getText().isEmpty() && visiblePassword.getText().isEmpty()) {
                authMessage.setText("Enter your password.");
                (visiblePassword.isVisible() ? visiblePassword : password).requestFocus();
                return;
            }
            String enteredPassword = visiblePassword.isVisible()
                    ? visiblePassword.getText() : password.getText();
            char[] secret = enteredPassword.toCharArray();
            try {
                UserAccount account = authenticationService.authenticate(username.getText(), secret);
                java.util.Arrays.fill(secret, '\0');
                password.clear();
                visiblePassword.clear();
                if (account == null) {
                    authMessage.setText("Invalid username/email or password.");
                    (visiblePassword.isVisible() ? visiblePassword : password).requestFocus();
                    return;
                }
                UserSession session = new UserSession(account.userId(), account.username(),
                        account.fullName(), account.role());
                if (account.passwordChangeRequired() && !promptPasswordChange(session)) {
                    authMessage.setText("Change the temporary password to continue.");
                    return;
                }
                openPlayer(session);
            } catch (SQLException exception) {
                java.util.Arrays.fill(secret, '\0');
                password.clear();
                visiblePassword.clear();
                activeSession = null;
                clearSessionData();
                authMessage.setText("Sign-in is unavailable: " + databaseErrorMessage(exception));
            } catch (Exception exception) {
                java.util.Arrays.fill(secret, '\0');
                password.clear();
                visiblePassword.clear();
                clearSessionData();
                authMessage.setText(exception.getMessage() == null
                        ? "Could not complete sign-in (" + exception.getClass().getSimpleName() + ")."
                        : "Could not complete sign-in: " + exception.getMessage());
            }
        });
        username.setOnAction(event ->
                (visiblePassword.isVisible() ? visiblePassword : password).requestFocus());
        password.setOnAction(event -> loginButton.fire());
        visiblePassword.setOnAction(event -> loginButton.fire());
        Button signupButton = createButton("Create Account", "auth-secondary", this::showSignupView);
        Label title = new Label("Welcome back 👋");
        title.getStyleClass().add("auth-title");
        Label subtitle = new Label("Sign in to continue to your music.");
        subtitle.getStyleClass().add("auth-subtitle");
        Label playbackNote = new Label(
                "This is a learning project, so songs can be browsed, liked and organised into playlists — "
                        + "but audio playback is not available. Try the Algorithm Lab to see the data structures "
                        + "and algorithms in action.");
        playbackNote.getStyleClass().add("auth-note");
        playbackNote.setWrapText(true);
        Label usernameLabel = new Label("USERNAME OR EMAIL");
        usernameLabel.getStyleClass().add("auth-field-label");
        Label passwordLabel = new Label("PASSWORD");
        passwordLabel.getStyleClass().add("auth-field-label");
        VBox card = new VBox(14, title, subtitle, usernameLabel, username, passwordLabel,
                passwordRow, loginButton, signupButton, authMessage, playbackNote);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(480);
        showAuthenticationPanel(card, username);
    }

    private void showAuthenticationPanel(VBox card, javafx.scene.Node focusTarget) {
        if (authRoot == null) {
            authRoot = new StackPane();
            authRoot.getStyleClass().add("auth-scene");
            authBackgroundView = new ImageView(new Image(Objects.requireNonNull(
                    getClass().getResource("/com/musicplayer/Images/Login and signup.png"),
                    "Authentication background image is missing.")
                    .toExternalForm()));
            authBackgroundView.setPreserveRatio(true);
            authBackgroundView.setSmooth(true);
            authBackgroundView.setMouseTransparent(true);
            authBackgroundView.fitWidthProperty().bind(authRoot.widthProperty());
            authBackgroundView.fitHeightProperty().bind(authRoot.heightProperty());

            authPanelHost = new StackPane();
            authPanelHost.getStyleClass().add("auth-panel-host");
            authPanelHost.setMaxWidth(500);
            authPanelHost.setMaxHeight(Double.MAX_VALUE);
            authPanelHost.setTranslateX(-26);
            authPanelHost.setTranslateY(14);
            StackPane.setAlignment(authPanelHost, Pos.CENTER_RIGHT);
            StackPane.setMargin(authPanelHost, new Insets(28, 28, 22, 90));
            authRoot.getChildren().addAll(authBackgroundView, authPanelHost);
            authRoot.widthProperty().addListener((observable, oldWidth, newWidth) ->
                    resizeAuthenticationPanel());

            authScene = new Scene(authRoot, 1120, 760);
            authScene.getStylesheets().add(
                    getClass().getResource("/com/musicplayer/music-player.css").toExternalForm());
            primaryStage.setScene(authScene);
            primaryStage.show();
            applyFullscreenDefaults();
        } else if (primaryStage.getScene() != authScene) {
            primaryStage.setScene(authScene);
            primaryStage.setIconified(false);
            primaryStage.show();
            applyFullscreenDefaults();
        }

        authPanelScroll = new ScrollPane(card);
        authPanelScroll.setFitToWidth(true);
        authPanelScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        authPanelScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        authPanelScroll.getStyleClass().add("auth-panel-scroll");
        authPanelScroll.setMinWidth(0);
        authPanelScroll.maxHeightProperty().bind(authRoot.heightProperty().multiply(0.94));
        authPanelScroll.minHeightProperty().bind(authRoot.heightProperty().multiply(0.4));
        authPanelScroll.setOpacity(0);
        authPanelHost.getChildren().setAll(authPanelScroll);
        resizeAuthenticationPanel();
        FadeTransition fade = new FadeTransition(Duration.millis(180), authPanelScroll);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        Platform.runLater(focusTarget::requestFocus);
    }

    private void resizeAuthenticationPanel() {
        if (authPanelScroll == null || authRoot == null || authPanelHost == null) {
            return;
        }
        double panelWidth = Math.max(330, Math.min(450, authRoot.getWidth() * 0.35));
        authPanelScroll.setPrefWidth(panelWidth);
        authPanelScroll.setMaxWidth(panelWidth);
        authPanelHost.setMaxWidth(panelWidth);
    }

    private void showSignupView() {
        TextField fullName = new TextField();
        fullName.setPromptText("Full name");
        fullName.getStyleClass().add("auth-input");
        TextField username = new TextField();
        username.setPromptText("Username");
        username.getStyleClass().add("auth-input");
        TextField email = new TextField();
        email.setPromptText("you@gmail.com");
        email.getStyleClass().add("auth-input");
        PasswordField password = new PasswordField();
        password.setPromptText("Password (at least 8 characters)");
        password.getStyleClass().add("auth-input");
        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Password (at least 8 characters)");
        visiblePassword.getStyleClass().add("auth-input");
        password.textProperty().bindBidirectional(visiblePassword.textProperty());
        StackPane passwordInput = new StackPane(password, visiblePassword);
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);
        PasswordField confirmation = new PasswordField();
        confirmation.setPromptText("Confirm password");
        confirmation.getStyleClass().add("auth-input");
        TextField visibleConfirmation = new TextField();
        visibleConfirmation.setPromptText("Confirm password");
        visibleConfirmation.getStyleClass().add("auth-input");
        confirmation.textProperty().bindBidirectional(visibleConfirmation.textProperty());
        StackPane confirmationInput = new StackPane(confirmation, visibleConfirmation);
        visibleConfirmation.setManaged(false);
        visibleConfirmation.setVisible(false);
        ToggleButton reveal = new ToggleButton("Show passwords");
        reveal.getStyleClass().add("auth-reveal");
        reveal.selectedProperty().addListener((observable, oldValue, isVisible) -> {
            password.setManaged(!isVisible);
            password.setVisible(!isVisible);
            visiblePassword.setManaged(isVisible);
            visiblePassword.setVisible(isVisible);
            confirmation.setManaged(!isVisible);
            confirmation.setVisible(!isVisible);
            visibleConfirmation.setManaged(isVisible);
            visibleConfirmation.setVisible(isVisible);
            reveal.setText(isVisible ? "Hide passwords" : "Show passwords");
        });
        Label message = new Label();
        message.getStyleClass().add("auth-message");
        message.setWrapText(true);
        Button create = createButton("Create account", "auth-submit", () -> {
            if (fullName.getText().isBlank()) {
                message.setText("Enter your full name.");
                fullName.requestFocus();
                return;
            }
            if (username.getText().isBlank()) {
                message.setText("Enter a username.");
                username.requestFocus();
                return;
            }
            if (email.getText().isBlank()) {
                message.setText("Enter your email address.");
                email.requestFocus();
                return;
            }
            if (!email.getText().trim().matches("(?i)^[A-Za-z0-9._%+-]+@gmail\\.com$")) {
                message.setText("Enter a Gmail address ending with @gmail.com.");
                email.requestFocus();
                return;
            }
            if (password.getText().isEmpty()) {
                message.setText("Enter a password.");
                password.requestFocus();
                return;
            }
            if (confirmation.getText().isEmpty()) {
                message.setText("Confirm your password.");
                confirmation.requestFocus();
                return;
            }
            char[] first = password.getText().toCharArray();
            char[] second = confirmation.getText().toCharArray();
            try {
                authenticationService.register(fullName.getText(), username.getText(), email.getText(), first, second);
                java.util.Arrays.fill(first, '\0');
                java.util.Arrays.fill(second, '\0');
                password.clear();
                confirmation.clear();
                showLoginView("Account created. Sign in with your new account.");
            } catch (IllegalArgumentException exception) {
                java.util.Arrays.fill(first, '\0');
                java.util.Arrays.fill(second, '\0');
                message.setText(exception.getMessage());
            } catch (Exception exception) {
                java.util.Arrays.fill(first, '\0');
                java.util.Arrays.fill(second, '\0');
                password.clear();
                confirmation.clear();
                message.setText("Account creation failed. Please check your connection and try again.");
            }
        });
        create.setDefaultButton(true);
        addEnterFocus(fullName, username);
        addEnterFocus(username, email);
        addEnterFocus(email, password);
        addEnterFocus(visiblePassword, confirmation);
        addEnterFocus(password, confirmation);
        confirmation.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                create.fire();
            }
        });
        visibleConfirmation.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                create.fire();
            }
        });

        Label title = new Label("Create your account 🎵");
        title.getStyleClass().add("auth-title");
        Label subtitle = new Label("Build your own listening space.");
        subtitle.getStyleClass().add("auth-subtitle");
        Button back = createButton("Back to login", "secondary-button", () -> showLoginView(""));
        HBox passwordRow = new HBox(8, passwordInput, reveal);
        passwordRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(passwordInput, Priority.ALWAYS);
        VBox card = new VBox(10, title, subtitle,
                authField("FULL NAME", fullName),
                authField("USERNAME", username),
                authField("EMAIL ADDRESS", email),
                authField("PASSWORD", passwordRow),
                authField("CONFIRM PASSWORD", confirmationInput),
                create, back, message);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(480);
        showAuthenticationPanel(card, fullName);
    }

    private VBox authField(String caption, javafx.scene.Node input) {
        Label label = new Label(caption);
        label.getStyleClass().add("auth-field-label");
        return new VBox(6, label, input);
    }

    private void addEnterFocus(javafx.scene.control.TextInputControl input,
                               javafx.scene.Node nextControl) {
        input.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                nextControl.requestFocus();
            }
        });
    }

    private boolean promptPasswordChange(UserSession session) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change temporary password");
        dialog.setHeaderText("Set a new password before continuing");
        ButtonType save = new ButtonType("Change password", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        PasswordField first = new PasswordField();
        PasswordField second = new PasswordField();
        first.setPromptText("New password (at least 8 characters)");
        second.setPromptText("Confirm new password");
        GridPane fields = new GridPane();
        fields.setVgap(10);
        fields.setHgap(10);
        fields.addRow(0, new Label("New password"), first);
        fields.addRow(1, new Label("Confirm"), second);
        dialog.getDialogPane().setContent(fields);
        dialog.getDialogPane().lookupButton(save).addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    char[] password = first.getText().toCharArray();
                    char[] confirmation = second.getText().toCharArray();
                    try {
                        authenticationService.changePassword(session, password, confirmation);
                        java.util.Arrays.fill(password, '\0');
                        java.util.Arrays.fill(confirmation, '\0');
                    } catch (Exception exception) {
                        java.util.Arrays.fill(password, '\0');
                        java.util.Arrays.fill(confirmation, '\0');
                        showError("Password change failed", exception);
                        event.consume();
                    }
                });
        boolean changed = dialog.showAndWait().filter(save::equals).isPresent();
        first.clear();
        second.clear();
        return changed;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(218);
        sidebar.setPadding(new Insets(25, 14, 18, 14));

        Label brandMark = new Label("♫");
        brandMark.getStyleClass().add("brand-mark");
        Label brandName = new Label("MUSIC PLAYER\n& MANAGEMENT");
        brandName.getStyleClass().add("brand-name");
        HBox brand = new HBox(12, brandMark, brandName);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 0, 22, 4));

        sidebar.getChildren().add(brand);
        addNavigationLabel(sidebar, "DISCOVER");
        addNavigationButton(sidebar, "Home", "⌂   Home");
        addNavigationButton(sidebar, "Library", "♫   Music Library");
        addNavigationButton(sidebar, "Playlists", "▤   Playlists");
        addNavigationButton(sidebar, "Liked Songs", "♡   Liked Songs");
        addNavigationButton(sidebar, "Play Next", "≡   Play Next");
        addNavigationButton(sidebar, "Recently Played", "◷   Recently Played");
        addNavigationButton(sidebar, "Algorithm Lab", "⌘   Algorithm Lab");
        if (activeSession != null && activeSession.isAdmin()) {
            addNavigationLabel(sidebar, "MANAGEMENT");
            addNavigationButton(sidebar, "Admin Dashboard", "▦   Admin Dashboard");
            addNavigationButton(sidebar, "Manage Songs", "✎   Manage Songs");
            addNavigationButton(sidebar, "User Management", "♙   User Management");
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        Label sessionLabel = new Label("SIGNED IN");
        sessionLabel.getStyleClass().add("sidebar-kicker");
        String displayName = activeSession.fullName().isBlank()
                ? activeSession.username() : activeSession.fullName();
        Label avatar = new Label(displayName.substring(0, 1).toUpperCase(Locale.ROOT));
        avatar.getStyleClass().add("profile-avatar");
        Label accountName = new Label(displayName);
        accountName.getStyleClass().add("profile-name");
        Label accountRole = new Label(activeSession.role().name() + " ACCOUNT");
        accountRole.getStyleClass().add("profile-role");
        VBox profile = new VBox(3, accountName, accountRole);
        HBox account = new HBox(10, avatar, profile);
        account.setAlignment(Pos.CENTER_LEFT);
        Button logoutButton = createButton("Log out", "logout-button", this::logout);
        sidebar.getChildren().addAll(sessionLabel, account, logoutButton);
        return sidebar;
    }

    private void addNavigationLabel(VBox sidebar, String label) {
        Label heading = new Label(label);
        heading.getStyleClass().add("sidebar-kicker");
        VBox.setMargin(heading, new Insets(14, 10, 4, 10));
        sidebar.getChildren().add(heading);
    }

    private void addNavigationButton(VBox sidebar, String viewName, String label) {
        Button button = new Button(label);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setOnAction(event -> showView(viewName));
        sidebar.getChildren().add(button);
        navigationButtons.put(viewName, button);
    }

    private BorderPane buildWorkspace() {
        BorderPane workspace = new BorderPane();
        workspace.getStyleClass().add("workspace");

        sectionTitle = new Label();
        sectionTitle.getStyleClass().add("section-title");
        sectionDescription = new Label();
        sectionDescription.getStyleClass().add("section-description");
        trackCount = new Label();
        trackCount.getStyleClass().add("track-count");

        VBox heading = new VBox(6, sectionTitle, sectionDescription);
        HBox titleRow = new HBox(16, heading, trackCount);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(heading, Priority.ALWAYS);

        searchField = new TextField();
        searchField.setPromptText("Search songs, artists, albums");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            applySearch(newValue);
            if (!newValue.isBlank() && !"Library".equals(activeView)) {
                showView("Library");
            }
        });
        HBox searchBox = new HBox(10, new Label("⌕"), searchField);
        searchBox.getStyleClass().add("global-search");
        searchBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        HBox top = new HBox(14, searchBox);
        top.getStyleClass().add("topbar");
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(15, 26, 15, 26));
        HBox.setHgrow(searchBox, Priority.ALWAYS);
        workspace.setTop(top);

        pageContent = new VBox(22);
        pageContent.setPadding(new Insets(28, 28, 24, 28));
        pageHeader = new VBox(7, titleRow);
        pageContent.getChildren().add(pageHeader);
        pageScroll = new ScrollPane(pageContent);
        pageScroll.setFitToWidth(true);
        pageScroll.getStyleClass().add("page-scroll");
        workspace.setCenter(pageScroll);

        actionBar = new FlowPane();
        actionBar.setHgap(10);
        actionBar.setVgap(8);
        actionBar.setAlignment(Pos.CENTER_LEFT);
        actionBar.getStyleClass().add("action-bar");
        actionBar.setPadding(new Insets(12, 26, 12, 26));
        statusLabel = new Label("Loaded " + librarySongs.size() + " songs from MySQL.");
        statusLabel.getStyleClass().add("status-label");
        HBox statusRow = new HBox(statusLabel);
        statusRow.setPadding(new Insets(0, 28, 12, 28));
        workspace.setBottom(new VBox(actionBar, statusRow));
        return workspace;
    }

    private VBox buildNowPlayingPanel() {
        VBox panel = new VBox(16);
        panel.getStyleClass().add("now-playing-panel");
        panel.setPrefWidth(280);
        panel.setMinWidth(250);
        panel.setPadding(new Insets(24, 18, 20, 18));

        Label heading = new Label("NOW PLAYING");
        heading.getStyleClass().add("now-panel-heading");
        nowPlayingArtwork = createArtworkImageView(220);
        StackPane artwork = artworkFrame(nowPlayingArtwork, 220, "large-artwork");
        nowPlayingTitle = new Label("Nothing selected");
        nowPlayingTitle.getStyleClass().add("now-playing-title");
        nowPlayingTitle.setWrapText(true);
        nowPlayingTitle.setMaxWidth(Double.MAX_VALUE);
        nowPlayingArtist = new Label("Choose a song from your library");
        nowPlayingArtist.getStyleClass().add("now-playing-artist");
        nowPlayingArtist.setWrapText(true);
        nowPlayingDuration = new Label("Audio playback is not implemented");
        nowPlayingDuration.getStyleClass().add("now-playing-duration");
        nowPlayingDuration.setWrapText(true);

        nowLikeButton = createButton("♡", "like-button",
                () -> toggleLike(currentSong, nowLikeButton));
        nowLikeButton.setTooltip(new Tooltip("Like or unlike this song"));
        Button previous = createButton("◀", "player-control", this::selectPreviousTrack);
        Button select = createButton("▶", "player-primary", this::markSelectedAsPlayed);
        select.setTooltip(new Tooltip("Mark the selected song as played; no audio is produced"));
        Button next = createButton("▶|", "player-control", this::selectNextTrack);
        HBox controls = new HBox(10, previous, select, next);
        controls.setAlignment(Pos.CENTER);
        ProgressBar progress = new ProgressBar(0);
        progress.getStyleClass().add("player-progress");
        progress.setMaxWidth(Double.MAX_VALUE);
        Label playbackNote = new Label("Selection only · no audio playback");
        playbackNote.getStyleClass().add("muted-note");
        playbackNote.setWrapText(true);

        Label queueTitle = new Label("UP NEXT");
        queueTitle.getStyleClass().add("now-panel-heading");
        queuePreview = new VBox(8);
        Button openQueue = createButton("View queue", "text-button", () -> showView("Play Next"));
        panel.getChildren().addAll(heading, artwork, nowPlayingTitle, nowPlayingArtist,
                nowPlayingDuration, nowLikeButton, progress, controls, playbackNote,
                new Separator(), queueTitle, queuePreview, openQueue);
        updateQueuePreview();
        return panel;
    }

    private HBox buildPlayerBar() {
        bottomArtwork = createArtworkImageView(46);
        StackPane cover = artworkFrame(bottomArtwork, 46, "small-artwork");
        currentTrackTitle = new Label("Nothing selected");
        currentTrackTitle.getStyleClass().add("current-track-title");
        currentTrackDetails = new Label("Audio playback is not implemented");
        currentTrackDetails.getStyleClass().add("current-track-details");
        VBox track = new VBox(4, currentTrackTitle, currentTrackDetails);
        track.setMinWidth(145);
        track.setMaxWidth(220);
        bottomLikeButton = createButton("♡", "like-button",
                () -> toggleLike(currentSong, bottomLikeButton));
        HBox trackInfo = new HBox(10, cover, track, bottomLikeButton);
        trackInfo.getStyleClass().add("player-track");
        trackInfo.setAlignment(Pos.CENTER_LEFT);

        Button shuffle = createButton("⤨", "player-utility-control",
                () -> setStatus("Shuffle is unavailable because audio playback is not implemented."));
        shuffle.setTooltip(new Tooltip("Audio playback is not implemented"));
        Button previous = createButton("◀", "player-control", this::selectPreviousTrack);
        Button select = createButton("▶", "player-primary", this::markSelectedAsPlayed);
        select.setTooltip(new Tooltip("Mark the selected song as played; no audio is produced"));
        Button next = createButton("▶|", "player-control", this::selectNextTrack);
        Button repeat = createButton("↻", "player-utility-control",
                () -> setStatus("Repeat is unavailable because audio playback is not implemented."));
        repeat.setTooltip(new Tooltip("Audio playback is not implemented"));
        HBox controls = new HBox(12, shuffle, previous, select, next, repeat);
        controls.setAlignment(Pos.CENTER);
        Label audioStatus = new Label("Track selection only · audio playback unavailable");
        audioStatus.getStyleClass().add("player-audio-note");
        VBox playback = new VBox(7, controls, audioStatus);
        playback.setAlignment(Pos.CENTER);
        HBox.setHgrow(playback, Priority.ALWAYS);
        volumeSlider = new Slider(0, 100, previousVolume);
        volumeSlider.setPrefWidth(120);
        volumeSlider.setMinWidth(80);
        volumeSlider.getStyleClass().add("volume-slider");
        volumeSlider.setAccessibleText("Volume preference, UI only");
        volumeIcon = createButton("🔊", "volume-icon", this::toggleVolumeMute);
        volumeIcon.setTooltip(new Tooltip("Mute or restore the session volume preference"));
        volumePercent = new Label();
        volumePercent.getStyleClass().add("volume-percent");
        volumePercent.setManaged(true);
        volumePercent.setVisible(true);
        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            double value = newValue.doubleValue();
            if (value > 0) {
                previousVolume = value;
            }
            if (activeUserId != null) {
                String key = "user-" + activeUserId + "-volume";
                volumePreferences.putDouble(key, value);
                volumePreferences.putDouble(key + "-restore", previousVolume);
            }
            updateVolumeIndicator(value);
        });
        HBox volumeBox = new HBox(8, volumeIcon, volumeSlider, volumePercent);
        volumeBox.getStyleClass().add("volume-control");
        volumeBox.setAlignment(Pos.CENTER_RIGHT);
        volumeBox.setMinWidth(220);
        volumeSlider.setPrefWidth(120);
        volumeSlider.setMinWidth(100);
        volumePercent.setMinWidth(38);
        Tooltip.install(volumeBox,
                new Tooltip("Session preference only — audio playback is not implemented"));
        updateVolumeIndicator(volumeSlider.getValue());

        HBox bar = new HBox(22, trackInfo, playback, volumeBox);
        bar.getStyleClass().add("persistent-player");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 22, 12, 22));
        return bar;
    }

    private void toggleVolumeMute() {
        if (volumeSlider == null) {
            return;
        }
        if (volumeSlider.getValue() > 0) {
            previousVolume = volumeSlider.getValue();
            volumeSlider.setValue(0);
        } else {
            volumeSlider.setValue(previousVolume > 0 ? previousVolume : 65);
        }
    }

    private void updateVolumeIndicator(double volume) {
        if (volumeIcon == null) {
            return;
        }
        volumeIcon.setText(volume <= 0 ? "🔇" : volume <= 30 ? "🔈" : volume <= 70 ? "🔉" : "🔊");
        volumePercent.setText(Math.round(volume) + "%");
        if (volumeSlider != null) {
            volumeSlider.setTooltip(new Tooltip("Volume preference: " + Math.round(volume)
                    + "% (UI only; no audio playback)"));
        }
    }

    private void showVolumePercent(boolean show) {
        if (volumePercent != null) {
            volumePercent.setManaged(true);
            volumePercent.setVisible(true);
        }
    }

    private ImageView createArtworkImageView(double size) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        return imageView;
    }

    private StackPane artworkFrame(ImageView imageView, double size, String styleClass) {
        Label fallback = new Label("♫");
        fallback.getStyleClass().add("artwork-fallback");
        StackPane frame = new StackPane(fallback, imageView);
        frame.getStyleClass().addAll("artwork-frame", styleClass);
        frame.setMinSize(size, size);
        frame.setPrefSize(size, size);
        frame.setMaxSize(size, size);
        return frame;
    }

    private void loadArtwork(ImageView imageView, Song song) {
        if (imageView == null || song == null) {
            return;
        }
        String key = song.getSongId() + ":" + song.getArtistName() + ":" + song.getSongName();
        imageView.setUserData(key);
        imageView.setImage(null);
        imageView.setOpacity(0);
        artworkService.loadArtwork(song, image -> {
            if (key.equals(imageView.getUserData()) && image != null && !image.isError()) {
                imageView.setImage(image);
                imageView.setOpacity(1);
                if (imageView.getParent() instanceof StackPane frame
                        && frame.getChildren().get(0) instanceof Label fallback) {
                    fallback.setVisible(false);
                }
            }
        });
    }

    private void loadRemoteArtwork(ImageView imageView, String url) {
        loadRemoteArtwork(imageView, url, () -> { });
    }

    private void loadRemoteArtwork(ImageView imageView, String url, Runnable loaded) {
        imageView.setUserData(url);
        artworkService.loadRemoteImage(url, image -> {
            if (url.equals(imageView.getUserData())) {
                if (image != null && !image.isError()) {
                    imageView.setImage(image);
                    if (featuredArtwork != imageView) {
                        imageView.setOpacity(1);
                    }
                    if (imageView.getParent() instanceof StackPane frame
                            && frame.getChildren().get(0) instanceof Label fallback) {
                        fallback.setVisible(false);
                    }
                }
                loaded.run();
            }
        });
    }

    private TableView<Song> createSongTable() {
        TableView<Song> table = new TableView<>();
        table.getStyleClass().add("song-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No songs in this view"));

        TableColumn<Song, Song> coverColumn = new TableColumn<>("");
        coverColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue()));
        coverColumn.setPrefWidth(58);
        coverColumn.setMinWidth(58);
        coverColumn.setSortable(false);
        coverColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                if (empty || song == null) {
                    setGraphic(null);
                    return;
                }
                ImageView cover = createArtworkImageView(38);
                setGraphic(artworkFrame(cover, 38, "small-artwork"));
                loadArtwork(cover, song);
            }
        });

        TableColumn<Song, String> titleColumn = new TableColumn<>("TITLE");
        titleColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().getSongName()));
        titleColumn.setPrefWidth(220);
        titleColumn.setCellFactory(column -> createSongTextCell("song-title-cell"));

        TableColumn<Song, String> artistColumn = new TableColumn<>("ARTIST");
        artistColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().getArtistName()));
        artistColumn.setPrefWidth(220);
        artistColumn.setCellFactory(column -> createSongTextCell("song-secondary-cell"));

        TableColumn<Song, String> albumColumn = new TableColumn<>("ALBUM");
        albumColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().getAlbumName()));
        albumColumn.setPrefWidth(220);
        albumColumn.setCellFactory(column -> createSongTextCell("song-secondary-cell"));

        TableColumn<Song, String> durationColumn = new TableColumn<>("DURATION");
        durationColumn.setCellValueFactory(cellData ->
            new ReadOnlyStringWrapper(cellData.getValue().getDuration()));
        durationColumn.setPrefWidth(100);
        durationColumn.setCellFactory(column -> createSongTextCell("song-duration-cell"));

        TableColumn<Song, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(Integer.toString(cellData.getValue().getSongId())));
        idColumn.setPrefWidth(70);
        idColumn.setCellFactory(column -> createSongTextCell("song-id-cell"));
        TableColumn<Song, Song> actionsColumn = new TableColumn<>("ACTIONS");
        actionsColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue()));
        actionsColumn.setPrefWidth(166);
        actionsColumn.setSortable(false);
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final HBox actions;
            private final Button like;

            {
                Button play = createButton("▶", "row-action-button",
                        () -> playSong(getItem()));
                play.setTooltip(new Tooltip("Mark as played; audio playback is not implemented"));
                like = new Button("♡");
                like.getStyleClass().add("row-action-button");
                like.setTooltip(new Tooltip("Like or unlike"));
                like.setOnAction(event -> toggleLike(getItem(), like));
                Button queue = createButton("+", "row-action-button",
                        () -> addSongToQueue(getItem()));
                queue.setTooltip(new Tooltip("Add to Play Next"));
                Button playlist = createButton("♫", "row-action-button",
                        () -> choosePlaylistForSong(getItem()));
                playlist.setTooltip(new Tooltip("Add to your playlist"));
                actions = new HBox(4, play, like, queue, playlist);
                actions.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                if (empty || song == null) {
                    setGraphic(null);
                    return;
                }
                updateLikeButton(like, likedSongsList != null
                        && likedSongsList.isLiked(song.getSongId()));
                setGraphic(actions);
            }
        });
        table.getColumns().addAll(idColumn, coverColumn, titleColumn, artistColumn,
                albumColumn, durationColumn, actionsColumn);
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSong, newSong) -> updateSelectionStatus(newSong)
        );
        table.setRowFactory(view -> {
            javafx.scene.control.TableRow<Song> row = new javafx.scene.control.TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    playSong(row.getItem());
                }
            });
            return row;
        });
        table.setItems(filteredSongs);
        return table;
    }

    private TableCell<Song, String> createSongTextCell(String styleClass) {
        return new TableCell<>() {
            {
                getStyleClass().add(styleClass);
            }

            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : value);
            }
        };
    }

    private void showView(String viewName) {
        if ((viewName.equals("Admin Dashboard") || viewName.equals("Manage Songs")
                || viewName.equals("User Management")) && !requireAdmin()) {
            return;
        }
        if (featuredCarouselTimeline != null) {
            featuredCarouselTimeline.stop();
        }
        activeView = viewName;
        boolean allSongsView = "Library".equals(viewName);
        pageScroll.setFitToHeight(allSongsView);
        pageContent.setSpacing(allSongsView ? 14 : 22);
        pageContent.setPadding(allSongsView
                ? new Insets(20, 24, 16, 24)
                : new Insets(28, 28, 24, 28));
        sectionTitle.getStyleClass().remove("all-songs-title");
        if (allSongsView) {
            sectionTitle.getStyleClass().add("all-songs-title");
        }
        sectionTitle.setText(viewName.equals("Library") ? "All Songs" : viewName.equals("Playlist")
                ? activePlaylist == null ? "Playlist" : activePlaylist.playlistName()
                : viewName.equals("Playlists") ? "Playlists" : viewName);
        sectionDescription.setText(switch (viewName) {
            case "Home" -> "Your music, playlists and listening history in one place.";
            case "Playlist" -> "Songs in the selected database playlist.";
            case "Playlists" -> "Explore public collections and manage playlists private to your account.";
            case "Liked Songs" -> "Your saved liked songs.";
            case "Play Next" -> "Your session queue, managed by the linked queue data structure.";
            case "Recently Played" -> "Listening history persisted for your signed-in account.";
            case "Algorithm Lab" -> "Explore the actual data structures and algorithms used by this project.";
            case "Admin Dashboard" -> "Live MySQL statistics and administrator tools.";
            case "Manage Songs" -> "Add, edit, search, and safely delete library songs.";
            case "User Management" -> "Registered account details. Passwords and hashes are never displayed.";
            default -> "";
        });
        sectionDescription.setVisible(!"Library".equals(viewName));
        sectionDescription.setManaged(!"Library".equals(viewName));
        trackCount.setVisible(!"Library".equals(viewName));
        trackCount.setManaged(!"Library".equals(viewName));

        songTable.getSelectionModel().clearSelection();
        songTable.setItems(switch (viewName) {
            case "Library" -> filteredSongs;
            case "Playlist" -> playlistSongs;
            case "Liked Songs" -> likedSongs;
            case "Play Next" -> queuedSongs;
            case "Recently Played" -> recentlyPlayedSongs;
            case "Algorithm Lab" -> algorithmResultSongs;
            case "Admin Dashboard" -> filteredSongs;
            case "Manage Songs" -> filteredSongs;
            default -> librarySongs;
        });
        if (pageContent != null && pageHeader != null) {
            pageContent.getChildren().setAll(pageHeader);
            javafx.scene.Node body = switch (viewName) {
                case "Home" -> buildHomePage();
                case "Library" -> buildSongTablePage(null, filteredSongs);
                case "Playlists" -> buildPlaylistsPage();
                case "Playlist" -> buildOpenPlaylistPage();
                case "Liked Songs" -> buildSongTablePage(
                        likedSongs.size() + " songs saved to your personal collection", likedSongs);
                case "Play Next" -> buildQueuePage();
                case "Recently Played" -> buildRecentlyPlayedPage();
                case "Algorithm Lab" -> buildAlgorithmPage();
                case "Admin Dashboard" -> buildAdminDashboardPage();
                case "Manage Songs" -> buildSongTablePage("Catalogue changes are saved directly to MySQL",
                        filteredSongs);
                case "User Management" -> buildUserManagementPage();
                default -> buildEmptyState("Page unavailable", "Choose a section from the sidebar.");
            };
            pageContent.getChildren().add(body);
            VBox.setVgrow(body, allSongsView ? Priority.ALWAYS : Priority.NEVER);
        }
        rebuildActionBar();
        updateTrackCount();
        updateNavigationStyles();
        if ("Admin Dashboard".equals(viewName)) {
            refreshAdminStats();
        }
        if ("User Management".equals(viewName)) {
            refreshUserSummaries();
        }
        if ("Home".equals(viewName)) {
            startFeaturedCarousel();
        }
        updateQueuePreview();
    }

    private void updateNavigationStyles() {
        navigationButtons.forEach((viewName, button) -> {
            boolean selected = viewName.equals(activeView)
                    || (viewName.equals("Playlists") && activeView.equals("Playlist"));
            button.getStyleClass().remove("nav-button-active");
            if (selected) {
                button.getStyleClass().add("nav-button-active");
            }
        });
    }

    private VBox buildHomePage() {
        VBox home = new VBox(26);
        home.getChildren().add(buildFeaturedBanner());

        home.getChildren().add(sectionHeading("Continue Listening", "Pick up where you left off"));
        HBox listeningCards = new HBox(14);
        for (String title : List.of("Believer", "Radioactive", "Shape of You")) {
            Song song = findSongByTitle(title);
            if (song != null) {
                listeningCards.getChildren().add(buildSongCard(song, 150));
            }
        }
        if (listeningCards.getChildren().isEmpty()) {
            home.getChildren().add(buildEmptyState("Your library is ready",
                    "Songs added to MySQL will appear here."));
        } else {
            home.getChildren().add(horizontalScroller(listeningCards));
        }

        home.getChildren().add(sectionHeading("Made For You", "Shared playlists available to every account"));
        HBox mixes = new HBox(14);
        for (PlaylistRecord publicPlaylist : publicPlaylists) {
            mixes.getChildren().add(buildPlaylistCard(publicPlaylist));
        }
        if (mixes.getChildren().isEmpty()) {
            home.getChildren().add(buildEmptyState("Public playlists are unavailable",
                    "The shared playlist catalogue could not be loaded from MySQL."));
        } else {
            home.getChildren().add(horizontalScroller(mixes));
        }

        home.getChildren().add(sectionHeading("Recently Played", "Your saved listening history"));
        if (recentlyPlayedSongs.isEmpty()) {
            home.getChildren().add(buildEmptyState("Nothing played yet",
                    "Choose a song and mark it as played to add it to your history."));
        } else {
            home.getChildren().add(buildSongTablePage("Most recent first", recentlyPlayedSongs));
        }

        HBox playlistHeading = sectionHeading("Your Playlists", "Private collections saved to your account");
        Button create = createButton("+ Create playlist", "secondary-button", this::createPlaylist);
        playlistHeading.getChildren().add(create);
        home.getChildren().add(playlistHeading);
        if (savedPlaylists.isEmpty()) {
            home.getChildren().add(buildEmptyState("Create your first playlist",
                    "Playlists you create are stored with your account in MySQL."));
        } else {
            HBox cards = new HBox(14);
            for (PlaylistRecord saved : savedPlaylists) {
                cards.getChildren().add(buildPlaylistCard(saved));
            }
            home.getChildren().add(horizontalScroller(cards));
        }
        return home;
    }

    private StackPane buildFeaturedBanner() {
        StackPane banner = new StackPane();
        banner.getStyleClass().add("featured-banner");
        banner.setMinWidth(0);
        banner.setMaxWidth(Double.MAX_VALUE);
        List<PlaylistRecord> playlists = orderedPublicPlaylists();
        if (playlists.isEmpty()) {
            return banner;
        }

        featuredPlaylistIndex = Math.floorMod(featuredPlaylistIndex, playlists.size());
        PlaylistRecord firstPlaylist = playlists.get(featuredPlaylistIndex);
        Image firstImage = loadPlaylistBanner(firstPlaylist.playlistName());
        featuredArtwork = new ImageView(firstImage);
        featuredArtwork.setPreserveRatio(true);
        featuredArtwork.setSmooth(true);
        featuredArtwork.fitWidthProperty().bind(banner.widthProperty());
        featuredArtwork.fitHeightProperty().bind(banner.widthProperty()
                .divide(firstImage.getWidth() / firstImage.getHeight()));

        Pane hitTargets = new Pane();
        hitTargets.setPickOnBounds(false);
        hitTargets.getStyleClass().add("featured-hit-targets");
        hitTargets.prefWidthProperty().bind(banner.widthProperty());
        hitTargets.prefHeightProperty().bind(banner.heightProperty());
        hitTargets.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        featuredExploreTarget = addFeaturedHitTarget(hitTargets, "Explore " + firstPlaylist.playlistName(),
                0.063, 0.54, 0.205, 0.15,
                () -> openFeaturedPlaylist());
        addFeaturedHitTarget(hitTargets, "Previous playlist",
                0.063, 0.735, 0.045, 0.135,
                () -> showFeaturedSlide(featuredPlaylistIndex - 1));
        for (int index = 0; index < playlists.size(); index++) {
            int slide = index;
            double indicatorCenter = 0.136 + index * 0.0235;
            addFeaturedHitTarget(hitTargets, "Show " + playlists.get(index).playlistName(),
                    indicatorCenter - 0.009, 0.78, 0.018, 0.045,
                    () -> showFeaturedSlide(slide));
        }
        addFeaturedHitTarget(hitTargets, "Next playlist",
                0.258, 0.735, 0.045, 0.135,
                () -> showFeaturedSlide(featuredPlaylistIndex + 1));

        banner.prefHeightProperty().bind(featuredArtwork.fitHeightProperty());
        banner.minHeightProperty().bind(banner.prefHeightProperty());
        banner.getChildren().addAll(featuredArtwork, hitTargets);
        banner.setOnMouseEntered(event -> {
            if (featuredCarouselTimeline != null) {
                featuredCarouselTimeline.pause();
            }
        });
        banner.setOnMouseExited(event -> {
            if (activeView.equals("Home") && featuredCarouselTimeline != null) {
                featuredCarouselTimeline.playFromStart();
            }
        });
        return banner;
    }

    private Button addFeaturedHitTarget(Pane targetPane, String description,
                                        double x, double y, double width, double height,
                                        Runnable action) {
        Button target = new Button();
        target.getStyleClass().add("featured-hit-target");
        target.setAccessibleText(description);
        target.setFocusTraversable(true);
        target.setOnAction(event -> action.run());
        target.layoutXProperty().bind(targetPane.widthProperty().multiply(x));
        target.layoutYProperty().bind(targetPane.heightProperty().multiply(y));
        target.prefWidthProperty().bind(targetPane.widthProperty().multiply(width));
        target.prefHeightProperty().bind(targetPane.heightProperty().multiply(height));
        target.minWidthProperty().bind(target.prefWidthProperty());
        target.maxWidthProperty().bind(target.prefWidthProperty());
        target.minHeightProperty().bind(target.prefHeightProperty());
        target.maxHeightProperty().bind(target.prefHeightProperty());
        targetPane.getChildren().add(target);
        return target;
    }

    private void openFeaturedPlaylist() {
        List<PlaylistRecord> playlists = orderedPublicPlaylists();
        if (!playlists.isEmpty()) {
            openPlaylist(playlists.get(Math.floorMod(featuredPlaylistIndex, playlists.size())));
        }
    }

    private Image loadPlaylistBanner(String playlistName) {
        return playlistBannerImages.computeIfAbsent(playlistName, name -> {
            String filename = PUBLIC_PLAYLIST_IMAGES.get(name);
            if (filename == null) {
                throw new IllegalArgumentException("No banner image is configured for " + name);
            }
            return new Image(Objects.requireNonNull(
                    getClass().getResource("/com/musicplayer/Images/" + filename),
                    "Playlist banner is missing: " + filename).toExternalForm());
        });
    }

    private List<PlaylistRecord> orderedPublicPlaylists() {
        List<String> names = List.of("Daily Mix", "Focus Mode", "Chill Hits", "Workout Boost", "Late Night Vibes");
        List<PlaylistRecord> ordered = new ArrayList<>();
        for (String name : names) {
            publicPlaylists.stream()
                    .filter(item -> item.playlistName().equalsIgnoreCase(name))
                    .findFirst()
                    .ifPresent(ordered::add);
        }
        return ordered;
    }

    private void startFeaturedCarousel() {
        if (featuredCarouselTimeline == null) {
            featuredCarouselTimeline = new Timeline(new KeyFrame(Duration.seconds(2.5),
                    event -> showFeaturedSlide(featuredPlaylistIndex + 1)));
            featuredCarouselTimeline.setCycleCount(Timeline.INDEFINITE);
        }
        if (orderedPublicPlaylists().size() > 1) {
            featuredCarouselTimeline.playFromStart();
        }
    }

    private void showFeaturedSlide(int requestedIndex) {
        List<PlaylistRecord> playlists = orderedPublicPlaylists();
        if (playlists.isEmpty() || featuredArtwork == null) {
            return;
        }
        featuredPlaylistIndex = Math.floorMod(requestedIndex, playlists.size());
        PlaylistRecord selected = playlists.get(featuredPlaylistIndex);
        featuredExploreTarget.setAccessibleText("Explore " + selected.playlistName());
        int generation = ++featuredSlideGeneration;
        if (featuredFadeTransition != null) {
            featuredFadeTransition.stop();
        }
        FadeTransition fadeOut = new FadeTransition(Duration.millis(130), featuredArtwork);
        fadeOut.setFromValue(featuredArtwork.getOpacity());
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(event -> {
            if (generation != featuredSlideGeneration) {
                return;
            }
            featuredArtwork.setImage(loadPlaylistBanner(selected.playlistName()));
            FadeTransition fadeIn = new FadeTransition(Duration.millis(220), featuredArtwork);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            featuredFadeTransition = fadeIn;
            fadeIn.play();
        });
        featuredFadeTransition = fadeOut;
        fadeOut.play();
    }

    private HBox sectionHeading(String title, String subtitle) {
        Label heading = new Label(title);
        heading.getStyleClass().add("page-section-title");
        Label detail = new Label(subtitle);
        detail.getStyleClass().add("page-section-subtitle");
        VBox labels = new VBox(4, heading, detail);
        HBox row = new HBox(labels);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(labels, Priority.ALWAYS);
        return row;
    }

    private VBox buildSongCard(Song song, double coverSize) {
        ImageView cover = createArtworkImageView(coverSize);
        StackPane artwork = artworkFrame(cover, coverSize, "card-artwork");
        loadArtwork(cover, song);
        Label title = new Label(song.getSongName());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);
        Label artist = new Label(song.getArtistName());
        artist.getStyleClass().add("card-subtitle");
        artist.setWrapText(true);
        Button play = createButton("▶", "row-action-button", () -> playSong(song));
        Button add = createButton("+", "row-action-button", () -> addSongToQueue(song));
        HBox actions = new HBox(8, play, add);
        VBox card = new VBox(9, artwork, title, artist, actions);
        card.getStyleClass().add("music-card");
        card.setPrefWidth(coverSize + 26);
        return card;
    }

    private ScrollPane horizontalScroller(HBox content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("horizontal-scroller");
        return scroll;
    }

    private Song findSongByTitle(String title) {
        return librarySongs.stream()
                .filter(song -> song.getSongName().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
    }

    private VBox buildSongTablePage(String caption, ObservableList<Song> songs) {
        songTable.setItems(songs);
        boolean allSongsView = "Library".equals(activeView);
        if (allSongsView) {
            songTable.setMinHeight(140);
            songTable.setPrefHeight(Region.USE_COMPUTED_SIZE);
        } else {
            songTable.setMinHeight(Region.USE_COMPUTED_SIZE);
            songTable.setPrefHeight(Math.min(560, Math.max(260, songs.size() * 52 + 58)));
        }
        songTable.setMaxHeight(Double.MAX_VALUE);
        VBox card;
        if (allSongsView) {
            card = new VBox(songTable);
            card.getStyleClass().add("all-songs-table-card");
        } else {
            Label description = new Label(caption);
            description.getStyleClass().add("table-caption");
            card = new VBox(10, description, songTable);
        }
        VBox.setVgrow(songTable, Priority.ALWAYS);
        card.setMinHeight(0);
        card.setMaxHeight(Double.MAX_VALUE);
        card.getStyleClass().add("table-card");
        return card;
    }

    private VBox buildPlaylistsPage() {
        VBox content = new VBox(18);
        HBox heading = sectionHeading("Public playlists", "Five shared collections, each available to every user");
        content.getChildren().add(heading);
        if (publicPlaylists.isEmpty()) {
            content.getChildren().add(buildEmptyState("Public playlists are unavailable",
                    "The shared playlist catalogue could not be loaded from MySQL."));
        } else {
            javafx.scene.layout.TilePane publicCards = new javafx.scene.layout.TilePane();
            publicCards.setHgap(14);
            publicCards.setVgap(14);
            publicCards.setPrefColumns(3);
            for (PlaylistRecord publicPlaylist : publicPlaylists) {
                publicCards.getChildren().add(buildPlaylistCard(publicPlaylist));
            }
            content.getChildren().add(publicCards);
        }
        HBox privateHeading = sectionHeading("Your Playlists", "Create and organize private collections");
        privateHeading.getChildren().add(createButton("+ New playlist", "primary-button", this::createPlaylist));
        content.getChildren().add(privateHeading);
        if (savedPlaylists.isEmpty()) {
            content.getChildren().add(buildEmptyState("No playlists yet",
                    "Create a playlist, then add tracks from your library."));
        } else {
            javafx.scene.layout.TilePane cards = new javafx.scene.layout.TilePane();
            cards.setHgap(14);
            cards.setVgap(14);
            cards.setPrefColumns(3);
            for (PlaylistRecord saved : savedPlaylists) {
                cards.getChildren().add(buildPlaylistCard(saved));
            }
            content.getChildren().add(cards);
        }
        return content;
    }

    private VBox buildPlaylistCard(PlaylistRecord saved) {
        Song coverSong = playlistCoverSongs.get(saved.playlistId());
        StackPane artwork;
        ImageView image = createArtworkImageView(176);
        artwork = artworkFrame(image, 176, "playlist-artwork");
        if (saved.isPublic()) {
            loadRemoteArtwork(image, publicPlaylistArtworkUrl(saved.playlistName()));
        } else if (coverSong != null) {
            loadArtwork(image, coverSong);
        }
        Label title = new Label(saved.playlistName());
        title.getStyleClass().add("card-title");
        int songCount = saved.isPublic()
                ? publicPlaylistSongCounts.getOrDefault(saved.playlistId(), 0)
                : playlistSongCounts.getOrDefault(saved.playlistId(), 0);
        Label count = new Label(songCount + (saved.isPublic()
                ? " songs · public collection" : " songs · private to your account"));
        count.getStyleClass().add("card-subtitle");
        Button open = createButton("Open playlist", "secondary-button", () -> openPlaylist(saved));
        VBox card = new VBox(10, artwork, title, count, open);
        card.getStyleClass().add("playlist-card");
        card.setPrefWidth(205);
        return card;
    }

    private String publicPlaylistArtworkUrl(String playlistName) {
        String image = switch (playlistName) {
            case "Daily Mix" -> "photo-1519608487953-e999c86e7455";
            case "Focus Mode" -> "photo-1519682337058-a94d519337bc";
            case "Chill Hits" -> "photo-1470252649378-9c29740c9fa8";
            case "Workout Boost" -> "photo-1534258936925-c58bed479fcb";
            default -> "photo-1519608487953-e999c86e7455";
        };
        return "https://images.unsplash.com/" + image + "?auto=format&fit=crop&w=800&h=800&q=85";
    }

    private void openPublicPlaylist(String systemKey) {
        publicPlaylists.stream()
                .filter(item -> item.playlistName().equalsIgnoreCase(
                        systemKey.replace('-', ' ')))
                .findFirst()
                .ifPresentOrElse(this::openPlaylist,
                        () -> setStatus("The requested public playlist is unavailable."));
    }

    private VBox buildOpenPlaylistPage() {
        VBox content = new VBox(16);
        if (activePlaylist == null) {
            content.getChildren().add(buildEmptyState("Choose a playlist",
                    "Open one of your saved playlists to view and manage its songs."));
            content.getChildren().add(buildPlaylistsPage());
            return content;
        }
        HBox banner = new HBox(18);
        banner.getStyleClass().add("playlist-summary-card");
        ImageView playlistImage = createArtworkImageView(118);
        StackPane artwork = artworkFrame(playlistImage, 118, "playlist-artwork");
        if (activePlaylist.isPublic()) {
            loadRemoteArtwork(playlistImage, publicPlaylistArtworkUrl(activePlaylist.playlistName()));
        } else {
            Song coverSong = playlistCoverSongs.get(activePlaylist.playlistId());
            if (coverSong != null) {
                loadArtwork(playlistImage, coverSong);
            }
        }
        Label title = new Label(activePlaylist.playlistName());
        title.getStyleClass().add("playlist-summary-title");
        Label detail = new Label(playlistSongs.size() + " songs · "
                + (activePlaylist.isPublic() ? "Shared public collection" : "Private to your account"));
        detail.getStyleClass().add("card-subtitle");
        VBox text = new VBox(9, new Label("YOUR PLAYLIST"), title, detail);
        text.setAlignment(Pos.CENTER_LEFT);
        banner.getChildren().addAll(artwork, text);
        content.getChildren().addAll(banner,
                buildSongTablePage("Songs saved in this playlist", playlistSongs));
        return content;
    }

    private VBox buildQueuePage() {
        VBox content = new VBox(16);
        if (currentSong != null) {
            HBox current = new HBox(12);
            current.getStyleClass().add("queue-current-card");
            Label title = new Label("Selected track: " + currentSong.getSongName());
            title.getStyleClass().add("card-title");
            Label detail = new Label(currentSong.getArtistName()
                    + " · track selection only, not audio playback");
            detail.getStyleClass().add("card-subtitle");
            current.getChildren().add(new VBox(6, title, detail));
            content.getChildren().add(current);
        }
        if (queuedSongs.isEmpty()) {
            content.getChildren().add(buildEmptyState("Your queue is empty",
                    "Use the + action on a song to add it to Play Next."));
        } else {
            content.getChildren().add(buildSongTablePage("Queue order is first in, first out", queuedSongs));
        }
        return content;
    }

    private VBox buildRecentlyPlayedPage() {
        VBox content = new VBox(16);
        if (historyTable == null) {
            historyTable = new TableView<>(recentEntries);
            historyTable.getStyleClass().add("song-table");
            historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            historyTable.setPlaceholder(new Label("No saved listening history."));
            historyTable.setPrefHeight(540);

            TableColumn<RecentlyPlayedEntry, RecentlyPlayedEntry> cover = new TableColumn<>("");
            cover.setCellValueFactory(value -> new ReadOnlyObjectWrapper<>(value.getValue()));
            cover.setPrefWidth(55);
            cover.setSortable(false);
            cover.setCellFactory(column -> new TableCell<>() {
                @Override
                protected void updateItem(RecentlyPlayedEntry entry, boolean empty) {
                    super.updateItem(entry, empty);
                    if (empty || entry == null) {
                        setGraphic(null);
                    } else {
                        ImageView image = createArtworkImageView(36);
                        setGraphic(artworkFrame(image, 36, "small-artwork"));
                        loadArtwork(image, entry.song());
                    }
                }
            });
            TableColumn<RecentlyPlayedEntry, String> title = new TableColumn<>("TITLE");
            title.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().song().getSongName()));
            TableColumn<RecentlyPlayedEntry, String> artist = new TableColumn<>("ARTIST");
            artist.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().song().getArtistName()));
            TableColumn<RecentlyPlayedEntry, String> album = new TableColumn<>("ALBUM");
            album.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().song().getAlbumName()));
            TableColumn<RecentlyPlayedEntry, String> duration = new TableColumn<>("DURATION");
            duration.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().song().getDuration()));
            TableColumn<RecentlyPlayedEntry, String> playedAt = new TableColumn<>("PLAYED AT");
            playedAt.setCellValueFactory(value -> new ReadOnlyStringWrapper(
                    value.getValue().playedAt().format(
                            java.time.format.DateTimeFormatter.ofPattern(
                                    "MMM d, yyyy · h:mm a", Locale.ROOT))));
            TableColumn<RecentlyPlayedEntry, RecentlyPlayedEntry> actions =
                    new TableColumn<>("ACTIONS");
            actions.setCellValueFactory(value -> new ReadOnlyObjectWrapper<>(value.getValue()));
            actions.setSortable(false);
            actions.setCellFactory(column -> new TableCell<>() {
                @Override
                protected void updateItem(RecentlyPlayedEntry entry, boolean empty) {
                    super.updateItem(entry, empty);
                    if (empty || entry == null) {
                        setGraphic(null);
                    } else {
                        Button play = createButton("▶", "row-action-button",
                                () -> playSong(entry.song()));
                        Button queue = createButton("+", "row-action-button",
                                () -> addSongToQueue(entry.song()));
                        setGraphic(new HBox(4, play, queue));
                    }
                }
            });
            historyTable.getColumns().addAll(cover, title, artist, album, duration, playedAt, actions);
        }
        historyTable.setItems(recentEntries);
        Label description = new Label(
                "Each record is stored for your account with the MySQL played_at timestamp.");
        description.getStyleClass().add("table-caption");
        VBox card = new VBox(10, description, historyTable);
        card.getStyleClass().add("table-card");
        content.getChildren().add(card);
        return content;
    }

    private VBox buildAlgorithmPage() {
        VBox content = new VBox(18);
        HBox intro = new HBox(14);
        intro.getStyleClass().add("algorithm-intro-card");
        Label mark = new Label("⌘");
        mark.getStyleClass().add("algorithm-mark");
        Label heading = new Label("Learn by running the real algorithms");
        heading.getStyleClass().add("card-title");
        Label detail = new Label("The controls below call the project's BST, graph, array, queue and stack implementations.");
        detail.getStyleClass().add("card-subtitle");
        detail.setWrapText(true);
        intro.getChildren().addAll(mark, new VBox(6, heading, detail));
        algorithmResultLabel = new Label("Choose an algorithm, enter its input if needed, then run it. "
                + "A short, plain-English explanation of how it works will appear here.");
        algorithmResultLabel.getStyleClass().add("algorithm-result");
        algorithmResultLabel.setWrapText(true);
        content.getChildren().addAll(intro, algorithmResultLabel,
                buildSongTablePage("Traversal order, search result or sorted output", algorithmResultSongs));
        return content;
    }

    private VBox buildAdminDashboardPage() {
        VBox content = new VBox(20);
        Label title = new Label("Catalogue overview");
        title.getStyleClass().add("page-section-title");
        dashboardStatsCards = new HBox(14);
        dashboardStatValues.clear();
        for (String name : List.of("Songs", "Users", "Playlists", "Likes")) {
            Label value = new Label("—");
            value.getStyleClass().add("stat-value");
            dashboardStatValues.put(name, value);
            VBox card = new VBox(10, new Label(name.toUpperCase(Locale.ROOT)), value);
            card.getStyleClass().add("stat-card");
            HBox.setHgrow(card, Priority.ALWAYS);
            dashboardStatsCards.getChildren().add(card);
        }
        HBox shortcuts = new HBox(10,
                createButton("Manage songs", "primary-button", () -> showView("Manage Songs")),
                createButton("Manage users", "secondary-button", () -> showView("User Management")));
        content.getChildren().addAll(title, dashboardStatsCards,
                sectionHeading("Quick actions", "Administrative changes are written to MySQL"),
                shortcuts,
                sectionHeading("Latest in the catalogue", "Select a track to edit it"),
                buildSongTablePage("Current database songs", filteredSongs));
        return content;
    }

    private VBox buildUserManagementPage() {
        VBox content = new VBox(16);
        if (userTable == null) {
            userTable = new TableView<>(userSummaries);
            userTable.getStyleClass().add("song-table");
            userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            userTable.setPlaceholder(new Label("No registered users."));
            TableColumn<UserSummary, String> id = new TableColumn<>("ID");
            id.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(Integer.toString(value.getValue().userId())));
            TableColumn<UserSummary, String> name = new TableColumn<>("NAME");
            name.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().fullName()));
            TableColumn<UserSummary, String> username = new TableColumn<>("USERNAME");
            username.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().username()));
            TableColumn<UserSummary, String> email = new TableColumn<>("EMAIL");
            email.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().email()));
            TableColumn<UserSummary, String> role = new TableColumn<>("ROLE");
            role.setCellValueFactory(value ->
                    new ReadOnlyStringWrapper(value.getValue().role().name()));
            userTable.getColumns().addAll(id, name, username, email, role);
            userTable.setPrefHeight(510);
        }
        Label note = new Label("Password hashes are never shown. Use Reset password to issue a temporary credential.");
        note.getStyleClass().add("table-caption");
        VBox card = new VBox(10, note, userTable);
        card.getStyleClass().add("table-card");
        content.getChildren().add(card);
        return content;
    }

    private VBox buildEmptyState(String title, String message) {
        Label heading = new Label(title);
        heading.getStyleClass().add("empty-title");
        Label detail = new Label(message);
        detail.getStyleClass().add("empty-description");
        detail.setWrapText(true);
        VBox state = new VBox(8, heading, detail);
        state.getStyleClass().add("empty-state");
        return state;
    }

    private void rebuildActionBar() {
        actionBar.getChildren().clear();
        playlistSelector = null;
        switch (activeView) {
            case "Home" -> actionBar.getChildren().add(createButton(
                    "Open music library", "primary-button", () -> showView("Library")));
            case "Library" -> actionBar.getChildren().addAll(
                    createButton("Add to playlist", "secondary-button", this::addSelectedToPlaylist),
                    createButton("Add to queue", "secondary-button", this::addSelectedToQueue),
                    createButton("Like selected", "secondary-button", this::likeSelectedSong)
            );
            case "Playlists" -> actionBar.getChildren().add(
                    createButton("Create playlist", "primary-button", this::createPlaylist));
            case "Playlist" -> buildPlaylistControls();
            case "Liked Songs" -> actionBar.getChildren().add(
                    createButton("Unlike selected", "secondary-button", this::unlikeSelectedSong));
            case "Play Next" -> actionBar.getChildren().addAll(
                    createButton("Advance queue", "primary-button", this::advanceQueue),
                    createButton("Remove selected", "secondary-button", this::removeSelectedFromQueue),
                    createButton("Clear queue", "secondary-button", this::clearQueue));
            case "Algorithm Lab" -> buildAlgorithmControls();
            case "Recently Played" -> actionBar.getChildren().add(
                    createButton("Mark selected as played", "secondary-button", this::markSelectedAsPlayed));
            case "Admin Dashboard" -> {
                if (activeSession != null && activeSession.isAdmin()) {
                    adminStatsLabel = new Label("Database statistics load from MySQL.");
                    adminStatsLabel.getStyleClass().add("admin-stats");
                    actionBar.getChildren().addAll(
                            adminStatsLabel,
                            createButton("Refresh statistics", "secondary-button", this::refreshAdminStats),
                            createButton("Manage songs", "primary-button", () -> showView("Manage Songs")),
                            createButton("Manage users", "secondary-button",
                                    () -> showView("User Management")));
                }
            }
            case "Manage Songs" -> {
                if (activeSession != null && activeSession.isAdmin()) {
                    actionBar.getChildren().addAll(
                            createButton("Add song", "primary-button", this::addSong),
                            createButton("Edit selected", "secondary-button", this::editSong),
                            createButton("Delete selected", "secondary-button", this::deleteSong),
                            createButton("Refresh library", "secondary-button", this::refreshLibrary));
                }
            }
            case "User Management" -> {
                if (activeSession != null && activeSession.isAdmin()) {
                    actionBar.getChildren().addAll(
                            createButton("Reset selected password", "primary-button",
                                    this::resetSelectedUserPassword),
                            createButton("Refresh users", "secondary-button", this::refreshUserSummaries));
                }
            }
            default -> { }
        }
    }

    private void buildPlaylistControls() {
        if (activePlaylist != null && activePlaylist.isPublic()) {
            actionBar.getChildren().addAll(
                    createButton("Add These Songs to Your Playlist", "primary-button",
                            this::bulkAddPublicSongs),
                    createButton("Add selected to playlist", "secondary-button",
                            this::addSelectedToPersonalPlaylist),
                    createButton("Add to queue", "secondary-button", this::addSelectedToQueue),
                    createButton("Like", "secondary-button", this::likeSelectedSong));
            return;
        }
        playlistSelector = new ComboBox<>(savedPlaylists);
        playlistSelector.setPromptText("Select playlist");
        playlistSelector.getStyleClass().add("playlist-selector");
        playlistSelector.setPrefWidth(175);
        playlistSelector.setOnAction(event -> {
            PlaylistRecord selectedPlaylist = playlistSelector.getValue();
            if (selectedPlaylist != null && (activePlaylist == null
                    || selectedPlaylist.playlistId() != activePlaylist.playlistId())) {
                openPlaylist(selectedPlaylist);
            }
        });
        if (activePlaylist != null) {
            playlistSelector.getSelectionModel().select(activePlaylist);
        }

        actionBar.getChildren().addAll(
                playlistSelector,
                createButton("New", "secondary-button", this::createPlaylist),
                createButton("Rename", "secondary-button", this::renamePlaylist),
                createButton("Delete", "secondary-button", this::deletePlaylist),
                createButton("Remove song", "secondary-button", this::removeSelectedFromPlaylist),
                createButton("Add to queue", "secondary-button", this::addSelectedToQueue),
                createButton("Like", "secondary-button", this::likeSelectedSong)
        );
    }

    private void resetSelectedUserPassword() {
        if (userTable == null || userTable.getSelectionModel().getSelectedItem() == null) {
            setStatus("Select a user first.");
            return;
        }
        resetUserPassword(userTable.getSelectionModel().getSelectedItem());
    }

    private void refreshUserSummaries() {
        if (activeSession == null || !activeSession.isAdmin()) {
            setStatus("Administrator access is required.");
            return;
        }
        try {
            userSummaries.setAll(adminDAO.getUserSummaries(activeSession));
            if (userTable != null) {
                userTable.setItems(userSummaries);
            }
            setStatus("Loaded " + userSummaries.size() + " registered users from MySQL.");
        } catch (Exception exception) {
            showError("Could not load user information", exception);
        }
    }

    private void showAccountInfo() {
        if (activeSession == null) {
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Account");
        alert.setHeaderText(activeSession.fullName());
        alert.setContentText("Username: @" + activeSession.username()
                + System.lineSeparator() + "Account type: " + activeSession.role()
                + System.lineSeparator() + "Playlists, likes and listening history are stored per account.");
        alert.showAndWait();
    }

    private void openPlaylist(PlaylistRecord savedPlaylist) {
        try {
            loadSavedPlaylist(savedPlaylist);
            showView("Playlist");
        } catch (SQLException exception) {
            showError("Could not load playlist", exception);
        }
    }

    private void loadSavedPlaylist(PlaylistRecord savedPlaylist) throws SQLException {
        List<Song> loadedSongs = playlistDAO.getSongs(activeSession, savedPlaylist.playlistId());
        DoublyLinkedPlaylist loadedPlaylist = new DoublyLinkedPlaylist();
        List<Song> songs = new java.util.ArrayList<>();
        for (Song storedSong : loadedSongs) {
            Song librarySong = songBST.search(storedSong.getSongId());
            if (librarySong != null) {
                loadedPlaylist.addSong(librarySong);
                songs.add(librarySong);
            }
        }

        activePlaylist = savedPlaylist;
        playlist = loadedPlaylist;
        playlistSongs.setAll(songs);
        Map<Integer, Song> coverSongs = new LinkedHashMap<>(playlistCoverSongs);
        if (songs.isEmpty()) {
            coverSongs.remove(savedPlaylist.playlistId());
        } else {
            coverSongs.put(savedPlaylist.playlistId(), songs.get(0));
        }
        playlistCoverSongs = Map.copyOf(coverSongs);
        setStatus("Loaded playlist: " + savedPlaylist.playlistName() + ".");
    }

    private void createPlaylist() {
        if (activeUserId == null) {
            setStatus("No database user is available to own a playlist.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create playlist");
        dialog.setHeaderText("Create a saved playlist");
        dialog.setContentText("Playlist name:");
        String playlistName = dialog.showAndWait().orElse("").trim();
        if (playlistName.isEmpty()) {
            return;
        }

        PlaylistRecord createdPlaylist = playlistDAO.createPlaylist(activeSession, playlistName);
        if (createdPlaylist == null) {
            setStatus("Playlist could not be saved to MySQL.");
            return;
        }

        savedPlaylists.add(createdPlaylist);
        Map<Integer, Integer> counts = new LinkedHashMap<>(playlistSongCounts);
        counts.put(createdPlaylist.playlistId(), 0);
        playlistSongCounts = Map.copyOf(counts);
        showView(activeView);
        if (playlistSelector != null) {
            playlistSelector.getSelectionModel().select(createdPlaylist);
        } else {
            try {
                loadSavedPlaylist(createdPlaylist);
            } catch (SQLException exception) {
                showError("Playlist was created but could not be loaded", exception);
                return;
            }
        }
        setStatus("Created saved playlist: " + createdPlaylist.playlistName() + ".");
    }

    private void renamePlaylist() {
        if (activeSession == null || activePlaylist == null) {
            setStatus("Select a saved playlist first.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(activePlaylist.playlistName());
        dialog.setTitle("Rename playlist");
        dialog.setHeaderText("Save the new name to MySQL");
        dialog.setContentText("Playlist name:");
        String name = dialog.showAndWait().orElse("").trim();
        if (name.isEmpty()) {
            return;
        }
        if (!playlistDAO.renamePlaylist(activeSession, activePlaylist.playlistId(), name)) {
            setStatus("Playlist could not be renamed in MySQL.");
            return;
        }
        activePlaylist = new PlaylistRecord(activePlaylist.playlistId(), name);
        for (int index = 0; index < savedPlaylists.size(); index++) {
            if (savedPlaylists.get(index).playlistId() == activePlaylist.playlistId()) {
                savedPlaylists.set(index, activePlaylist);
                break;
            }
        }
        sectionTitle.setText(name);
        if (playlistSelector != null) {
            playlistSelector.getSelectionModel().select(activePlaylist);
        }
        showView(activeView);
        setStatus("Renamed playlist to " + name + ".");
    }

    private void deletePlaylist() {
        if (activeUserId == null || activePlaylist == null) {
            setStatus("Select a saved playlist first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete playlist \"" + activePlaylist.playlistName() + "\" and its songs?",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.setTitle("Delete playlist");
        confirmation.setHeaderText("This removes the saved playlist from MySQL.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        PlaylistRecord deletedPlaylist = activePlaylist;
        if (!playlistDAO.deletePlaylist(activeSession, deletedPlaylist.playlistId())) {
            setStatus("Playlist could not be deleted from MySQL.");
            return;
        }

        savedPlaylists.removeIf(item -> item.playlistId() == deletedPlaylist.playlistId());
        Map<Integer, Integer> counts = new LinkedHashMap<>(playlistSongCounts);
        counts.remove(deletedPlaylist.playlistId());
        playlistSongCounts = Map.copyOf(counts);
        activePlaylist = null;
        playlistSongs.clear();
        playlist = new DoublyLinkedPlaylist();

        if (!savedPlaylists.isEmpty()) {
            PlaylistRecord nextPlaylist = savedPlaylists.get(0);
            try {
                loadSavedPlaylist(nextPlaylist);
            } catch (SQLException exception) {
                showError("Playlist was deleted but the next playlist could not be loaded", exception);
                return;
            }
            sectionTitle.setText(nextPlaylist.playlistName());
            if (playlistSelector != null) {
                playlistSelector.getSelectionModel().select(nextPlaylist);
            }
        } else {
            sectionTitle.setText("Playlist");
            updateTrackCount();
        }
        setStatus("Deleted playlist: " + deletedPlaylist.playlistName() + ".");
        showView(activeView);
    }

    private void buildAlgorithmControls() {
        algorithmSelector = new ComboBox<>(FXCollections.observableArrayList(
                "BST Inorder",
                "BST Preorder",
                "BST Postorder",
                "BST Search by Song ID",
                "Graph BFS",
                "Graph DFS",
                "Linear Name Search",
                "Binary Name Search",
                "Merge Sort by Name",
                "Merge Sort by Artist",
                "Greedy Time-Limited Playlist",
                "Balanced Delimiters"
        ));
        algorithmSelector.getSelectionModel().selectFirst();
        algorithmSelector.setOnAction(event -> updateAlgorithmInputPrompt());

        algorithmInput = new TextField();
        algorithmInput.setPromptText("Expression to validate");
        algorithmInput.getStyleClass().add("search-field");
        algorithmInput.setPrefWidth(300);
        useGreedyPlanButton = createButton(
            "Use plan as playlist", "secondary-button", this::useGreedyPlanAsPlaylist
        );
        useGreedyPlanButton.setVisible(false);
        useGreedyPlanButton.setManaged(false);

        actionBar.getChildren().addAll(
                algorithmSelector,
                algorithmInput,
            createButton("Run algorithm", "primary-button", this::runSelectedAlgorithm),
            useGreedyPlanButton
        );
        updateAlgorithmInputPrompt();
    }

    private void updateAlgorithmInputPrompt() {
        if (algorithmSelector == null || algorithmInput == null) {
            return;
        }

        String selection = algorithmSelector.getValue();
        boolean graphTraversal = "Graph BFS".equals(selection) || "Graph DFS".equals(selection);
        if (graphTraversal) {
            algorithmInput.setPromptText("Start Song ID (blank uses first song)");
        } else if ("Linear Name Search".equals(selection) || "Binary Name Search".equals(selection)) {
            algorithmInput.setPromptText("Exact song name");
        } else if ("BST Search by Song ID".equals(selection)) {
            algorithmInput.setPromptText("Song ID to search");
        } else if ("Balanced Delimiters".equals(selection)) {
            algorithmInput.setPromptText("Expression to validate");
        } else if ("Greedy Time-Limited Playlist".equals(selection)) {
            algorithmInput.setPromptText("Time limit in seconds");
        } else {
            algorithmInput.setPromptText("No input required for this algorithm");
        }
        updateGreedyPlanButton();
    }

    private void runSelectedAlgorithm() {
        String selection = algorithmSelector.getValue();
        algorithmResultSongs.clear();
        greedyPlaylistSelection = List.of();
        updateGreedyPlanButton();
        String input = algorithmInput.getText().trim();

        switch (selection) {
            case "BST Inorder" -> {
                List<Song> result = songBST.inOrderTraversal();
                algorithmResultSongs.setAll(result);
                displayAlgorithmResult(
                        result.size() + " songs, listed from the smallest Song ID to the largest.",
                        "A binary search tree keeps smaller IDs on the left and larger IDs on the right. "
                                + "An in-order walk reads the left side first, then the song itself, then the right side. "
                                + "Because the smallest ID is always handled first, the songs come out sorted by ID.");
            }
            case "BST Preorder" -> {
                List<Song> result = songBST.preOrderTraversal();
                algorithmResultSongs.setAll(result);
                displayAlgorithmResult(
                        result.size() + " songs, with each parent listed before its children.",
                        "Pre-order reads the current song first, then walks down the left side, then the right side. "
                                + "It is useful when you want to copy or draw the tree from the top down, because "
                                + "every parent is seen before its children.");
            }
            case "BST Postorder" -> {
                List<Song> result = songBST.postOrderTraversal();
                algorithmResultSongs.setAll(result);
                displayAlgorithmResult(
                        result.size() + " songs, with each child listed before its parent.",
                        "Post-order walks down the left side, then the right side, and saves the current song "
                                + "for last. It is the usual choice when deleting a tree, because a child is "
                                + "always handled before its parent.");
            }
            case "BST Search by Song ID" -> runBstSearch(input);
            case "Graph BFS", "Graph DFS" -> runGraphTraversal(selection);
            case "Linear Name Search" -> {
                SongLibrary.SearchResult result = library
                    .linearSearchBySongNameWithMetrics(algorithmInput.getText());
                if (result.song() != null) {
                    algorithmResultSongs.add(result.song());
                }
                displayAlgorithmResult(
                        result.song() == null ? "No song title matched exactly."
                                : "Matched: " + formatSong(result.song()),
                        "Linear search checks the song titles one after another from the start of the list and "
                                + "stops at the first exact match. It works on any order, but the more songs there "
                                + "are, the more titles it may have to read.");
            }
            case "Binary Name Search" -> {
                SongLibrary.SearchResult result = library
                    .binarySearchBySongNameWithMetrics(algorithmInput.getText());
                librarySongs.setAll(library.getSongs());
                if (result.song() != null) {
                    algorithmResultSongs.add(result.song());
                }
                displayAlgorithmResult(
                        result.song() == null ? "No song title matched exactly."
                                : "Matched: " + formatSong(result.song()),
                        "The titles are sorted first. Binary search opens the title in the middle: if the wanted "
                                + "title comes earlier, the right half is ignored; if it comes later, the left half "
                                + "is ignored. Half of the remaining songs disappear at every step, so it is much "
                                + "faster than checking titles one by one.");
            }
            case "Merge Sort by Name" -> {
                library.sortBySongName();
                librarySongs.setAll(library.getSongs());
                algorithmResultSongs.setAll(librarySongs);
                displayAlgorithmResult(
                        algorithmResultSongs.size() + " songs sorted alphabetically by title.",
                        "Merge sort keeps splitting the list in half until each pile holds a single song, then "
                                + "merges the small piles back together in alphabetical order. Merging two sorted "
                                + "piles is easy, so the whole library ends up sorted.");
            }
            case "Merge Sort by Artist" -> {
                library.sortByArtistName();
                librarySongs.setAll(library.getSongs());
                algorithmResultSongs.setAll(librarySongs);
                displayAlgorithmResult(
                        algorithmResultSongs.size() + " songs sorted by artist name.",
                        "The list is split in half again and again, then rebuilt by merging the piles in artist "
                                + "order. Songs by the same artist keep the order they had before, so the sort is "
                                + "stable.");
            }
            case "Greedy Time-Limited Playlist" -> buildGreedyPlaylistPlan();
            case "Balanced Delimiters" -> {
                boolean balanced = new ExpressionValidator()
                        .hasBalancedDelimiters(algorithmInput.getText());
                displayAlgorithmResult(balanced ? "Balanced" : "Not balanced",
                        "Opening brackets are pushed onto a stack. When a closing bracket appears it must match "
                                + "the bracket on top of the stack, which is then removed. If a closer arrives with "
                                + "nothing to match, or brackets are left at the end, the expression is not balanced.");
            }
            default -> setStatus("Choose an algorithm to run.");
        }

        updateTrackCount();
    }

    private void runBstSearch(String input) {
        int songId;
        try {
            songId = Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            displayAlgorithmResult("Enter a whole number to search by Song ID.",
                    "Lookup starts at the top of the tree. At every song the target ID is compared with the "
                            + "current ID: smaller goes left, larger goes right. Each step skips about half of the "
                            + "remaining songs, so even a large library is searched in very few steps.");
            return;
        }
        Song found = songBST.search(songId);
        if (found != null) {
            algorithmResultSongs.add(found);
        }
        displayAlgorithmResult(
                found == null ? "No song exists with ID " + songId + "." : "Found: " + formatSong(found),
                "Lookup starts at the top of the tree. At every song the target ID is compared with the "
                        + "current ID: smaller goes left, larger goes right. Each step skips about half of the "
                        + "remaining songs, so even a large library is searched in very few steps.");
    }

    private String formatSong(Song song) {
        return song.getSongId() + " · " + song.getSongName()
                + " — " + song.getArtistName();
    }

    private void displayAlgorithmResult(String summary, String explanation) {
        setStatus(summary);
        if (algorithmResultLabel != null) {
            algorithmResultLabel.setText("Algorithm: " + algorithmSelector.getValue()
                    + System.lineSeparator() + System.lineSeparator()
                    + "Result: " + summary
                    + System.lineSeparator() + System.lineSeparator()
                    + "How it works" + System.lineSeparator()
                    + explanation);
        }
    }

    private void buildGreedyPlaylistPlan() {
        int timeLimitSeconds;
        try {
            timeLimitSeconds = Integer.parseInt(algorithmInput.getText().trim());
        } catch (NumberFormatException exception) {
            displayAlgorithmResult("Enter a non-negative whole number of seconds.",
                    "A greedy algorithm takes the best-looking option right now without planning ahead. Here it "
                            + "keeps choosing the shortest song that still fits inside the time limit, which fits "
                            + "the largest number of songs into the time available.");
            return;
        }

        try {
            GreedyPlaylistBuilder.PlaylistPlan plan = new GreedyPlaylistBuilder()
                    .buildPlaylist(librarySongs, timeLimitSeconds);
            greedyPlaylistSelection = plan.songs();
            algorithmResultSongs.setAll(greedyPlaylistSelection);
            int minutes = plan.totalDurationSeconds() / 60;
            int seconds = plan.totalDurationSeconds() % 60;
            String total = minutes + ":" + String.format(Locale.ROOT, "%02d", seconds);
            displayAlgorithmResult(
                    greedyPlaylistSelection.size() + " songs chosen · " + total + " total.",
                    "A greedy algorithm takes the best-looking option right now without planning ahead. Here it "
                            + "keeps choosing the shortest song that still fits inside the time limit, which fits "
                            + "the largest number of songs into the time available. This plan is only saved when "
                            + "you choose to save it to a playlist.");
        } catch (IllegalArgumentException exception) {
            displayAlgorithmResult("No playlist plan.",
                    "A greedy algorithm takes the best-looking option right now without planning ahead. Here it "
                            + "keeps choosing the shortest song that still fits inside the time limit, which fits "
                            + "the largest number of songs into the time available.");
        }

        updateGreedyPlanButton();
    }

    private void updateGreedyPlanButton() {
        if (useGreedyPlanButton == null || algorithmSelector == null) {
            return;
        }
        boolean showButton = "Greedy Time-Limited Playlist".equals(algorithmSelector.getValue())
                && !greedyPlaylistSelection.isEmpty();
        useGreedyPlanButton.setVisible(showButton);
        useGreedyPlanButton.setManaged(showButton);
    }

    private void useGreedyPlanAsPlaylist() {
        if (activeUserId == null || activePlaylist == null) {
            setStatus("Select a saved playlist before saving a greedy plan.");
            return;
        }

        if (!playlistDAO.replaceSongs(activeSession, activePlaylist.playlistId(), greedyPlaylistSelection)) {
            setStatus("Could not save the greedy plan to MySQL; the active playlist was not changed.");
            return;
        }

        playlist = new DoublyLinkedPlaylist();
        playlistSongs.clear();

        for (Song selectedSong : greedyPlaylistSelection) {
            playlist.addSong(selectedSong);
            playlistSongs.add(selectedSong);
        }
        Map<Integer, Integer> counts = new LinkedHashMap<>(playlistSongCounts);
        counts.put(activePlaylist.playlistId(), playlistSongs.size());
        playlistSongCounts = Map.copyOf(counts);
        Map<Integer, Song> coverSongs = new LinkedHashMap<>(playlistCoverSongs);
        if (playlistSongs.isEmpty()) {
            coverSongs.remove(activePlaylist.playlistId());
        } else {
            coverSongs.put(activePlaylist.playlistId(), playlistSongs.get(0));
        }
        playlistCoverSongs = Map.copyOf(coverSongs);
        showAlgorithmSaveSuccess();

        setStatus("Saved " + greedyPlaylistSelection.size() + " songs to "
            + activePlaylist.playlistName() + ".");
    }

    private void runGraphTraversal(String traversalName) {
        if (librarySongs.isEmpty()) {
            setStatus("The library has no songs to traverse.");
            return;
        }

        int startSongId;
        try {
            String input = algorithmInput.getText().trim();
            startSongId = input.isEmpty()
                    ? librarySongs.get(0).getSongId()
                    : Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            setStatus("Enter a numeric Song ID to start the graph traversal.");
            return;
        }

        List<Song> traversal = "Graph BFS".equals(traversalName)
                ? songGraph.breadthFirstTraversal(startSongId)
                : songGraph.depthFirstTraversal(startSongId);
        algorithmResultSongs.setAll(traversal);

        if (traversal.isEmpty()) {
            displayAlgorithmResult("No song exists with Song ID " + startSongId + ".",
                    ("Graph BFS".equals(traversalName)
                            ? "Breadth-first search starts from one song and visits every direct neighbour first, "
                                    + "then their neighbours, like ripples spreading out. A queue decides which "
                                    + "song is visited next. "
                            : "Depth-first search follows one chain of connected songs as far as it can go, then "
                                    + "steps back and tries the next branch. A stack (or recursion) remembers where "
                                    + "it has been. ")
                            + "Songs are linked when they share an artist or album.");
        } else {
            displayAlgorithmResult(
                    traversal.size() + " songs reachable from Song ID " + startSongId + ".",
                    ("Graph BFS".equals(traversalName)
                            ? "Breadth-first search starts from one song and visits every direct neighbour first, "
                                    + "then their neighbours, like ripples spreading out. A queue decides which "
                                    + "song is visited next. "
                            : "Depth-first search follows one chain of connected songs as far as it can go, then "
                                    + "steps back and tries the next branch. A stack (or recursion) remembers where "
                                    + "it has been. ")
                            + "Songs are linked when they share an artist or album.");
        }
    }

    private void refreshAdminStats() {
        if (activeSession == null || !activeSession.isAdmin()) {
            setStatus("Administrator access is required.");
            return;
        }
        try {
            var stats = adminDAO.getStatistics(activeSession);
            String summary = "Songs: " + stats.songs() + "   Users: " + stats.users()
                    + "   Playlists: " + stats.playlists() + "   Likes: " + stats.likes();
            if (adminStatsLabel != null) {
                adminStatsLabel.setText(summary);
            }
            dashboardStatValues.forEach((name, value) -> value.setText(switch (name) {
                case "Songs" -> Integer.toString(stats.songs());
                case "Users" -> Integer.toString(stats.users());
                case "Playlists" -> Integer.toString(stats.playlists());
                case "Likes" -> Integer.toString(stats.likes());
                default -> "—";
            }));
            setStatus(summary);
        } catch (Exception exception) {
            showError("Could not load administrator statistics", exception);
        }
    }

    private void showUserInformation() {
        if (activeSession == null || !activeSession.isAdmin()) {
            setStatus("Administrator access is required.");
            return;
        }
        try {
            List<UserSummary> users = adminDAO.getUserSummaries(activeSession);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registered users");
            alert.setHeaderText("Users loaded from MySQL");
            alert.setContentText(users.isEmpty() ? "No registered users."
                    : users.stream().map(UserSummary::toString)
                            .collect(java.util.stream.Collectors.joining(System.lineSeparator())));
            alert.showAndWait();
            if (users.isEmpty()) {
                return;
            }
            ChoiceDialog<UserSummary> chooseUser = new ChoiceDialog<>(users.get(0), users);
            chooseUser.setTitle("Reset user password");
            chooseUser.setHeaderText("Choose an account to set a temporary password");
            chooseUser.setContentText("Account:");
            UserSummary selectedUser = chooseUser.showAndWait().orElse(null);
            if (selectedUser != null) {
                resetUserPassword(selectedUser);
            }
        } catch (Exception exception) {
            showError("Could not load user information", exception);
        }
    }

    private void resetUserPassword(UserSummary user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Reset user password");
        dialog.setHeaderText("The user must change this password after signing in");
        ButtonType save = new ButtonType("Set temporary password", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        PasswordField password = new PasswordField();
        PasswordField confirmation = new PasswordField();
        password.setPromptText("Temporary password (at least 8 characters)");
        confirmation.setPromptText("Confirm temporary password");
        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(10);
        fields.addRow(0, new Label("Password"), password);
        fields.addRow(1, new Label("Confirm"), confirmation);
        dialog.getDialogPane().setContent(fields);
        boolean[] saved = {false};
        dialog.getDialogPane().lookupButton(save).addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    char[] first = password.getText().toCharArray();
                    char[] second = confirmation.getText().toCharArray();
                    try {
                        saved[0] = adminDAO.resetUserPassword(activeSession, user.userId(), first, second);
                        if (!saved[0]) {
                            throw new SQLException("User password was not updated.");
                        }
                    } catch (Exception exception) {
                        showError("Could not reset user password", exception);
                        event.consume();
                    } finally {
                        java.util.Arrays.fill(first, '\0');
                        java.util.Arrays.fill(second, '\0');
                        password.clear();
                        confirmation.clear();
                    }
                });
        dialog.showAndWait();
        if (saved[0]) {
            setStatus("Temporary password saved for @" + user.username() + ".");
        }
    }

    private void addSong() {
        if (!requireAdmin()) {
            return;
        }
        SongForm form = showSongForm(null);
        if (form == null) {
            return;
        }
        try {
            Song added = adminDAO.addSong(activeSession, form.title(), form.artist(),
                    form.album(), form.duration());
            refreshLibrary();
            setStatus("Added " + added.getSongName() + " (ID " + added.getSongId() + ") to MySQL.");
        } catch (Exception exception) {
            showError("Could not add song", exception);
        }
    }

    private void editSong() {
        if (!requireAdmin()) {
            return;
        }
        Song selected = getSelectedSong();
        if (selected == null) {
            return;
        }
        SongForm form = showSongForm(selected);
        if (form == null) {
            return;
        }
        Song edited = new Song(selected.getSongId(), form.title(), form.artist(),
                form.album(), form.duration());
        try {
            if (adminDAO.updateSong(activeSession, edited)) {
                refreshLibrary();
                setStatus("Updated " + edited.getSongName() + " in MySQL.");
            } else {
                setStatus("The song was not found; no changes were saved.");
            }
        } catch (Exception exception) {
            showError("Could not update song", exception);
        }
    }

    private void deleteSong() {
        if (!requireAdmin()) {
            return;
        }
        Song selected = getSelectedSong();
        if (selected == null) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getSongName()
                        + "\"? Its playlist, like, and history links will also be removed.",
                ButtonType.CANCEL, ButtonType.OK);
        confirmation.setTitle("Delete song");
        confirmation.setHeaderText("This change is committed to MySQL.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            if (adminDAO.deleteSong(activeSession, selected.getSongId())) {
                refreshLibrary();
                setStatus("Deleted " + selected.getSongName() + " and related records from MySQL.");
            } else {
                setStatus("The song no longer exists; no records were changed.");
            }
        } catch (Exception exception) {
            showError("Could not delete song", exception);
        }
    }

    private record SongForm(String title, String artist, String album, String duration) {
    }

    private SongForm showSongForm(Song selected) {
        Dialog<ButtonType> dialog = new Dialog<>();
        boolean editing = selected != null;
        dialog.setTitle(editing ? "Edit song" : "Add song");
        dialog.setHeaderText(editing ? "Update song details in MySQL" : "Song ID will be generated by MySQL");
        ButtonType save = new ButtonType(editing ? "Save changes" : "Add song",
                ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        TextField title = new TextField(editing ? selected.getSongName() : "");
        TextField artist = new TextField(editing ? selected.getArtistName() : "");
        TextField album = new TextField(editing ? selected.getAlbumName() : "");
        TextField duration = new TextField(editing ? selected.getDuration() : "");
        title.setPromptText("Song name");
        artist.setPromptText("Artist name");
        album.setPromptText("Album name");
        duration.setPromptText("m:ss, for example 3:24");
        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(10);
        fields.addRow(0, new Label("Song name"), title);
        fields.addRow(1, new Label("Artist"), artist);
        fields.addRow(2, new Label("Album"), album);
        fields.addRow(3, new Label("Duration"), duration);
        dialog.getDialogPane().setContent(fields);

        dialog.getDialogPane().lookupButton(save).addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    if (title.getText().isBlank() || artist.getText().isBlank()
                            || album.getText().isBlank()
                            || !duration.getText().trim().matches("\\d{1,2}:([0-5]\\d)")) {
                        showError("Invalid song details",
                                new IllegalArgumentException("Enter title, artist, album, and duration as m:ss."));
                        event.consume();
                    }
                });
        if (dialog.showAndWait().filter(save::equals).isEmpty()) {
            return null;
        }
        return new SongForm(title.getText(), artist.getText(), album.getText(), duration.getText());
    }

    private boolean requireAdmin() {
        if (activeSession == null || !activeSession.isAdmin()) {
            setStatus("Administrator access is required.");
            return false;
        }
        return true;
    }

    private void refreshLibrary() {
        if (activeSession == null) {
            return;
        }
        try {
            loadSongs();
            if (searchField != null) {
                applySearch(searchField.getText());
            }
            if (songTable != null) {
                songTable.setItems(switch (activeView) {
                    case "Algorithm Lab" -> algorithmResultSongs;
                    case "Playlist" -> playlistSongs;
                    case "Liked Songs" -> likedSongs;
                    case "Play Next" -> queuedSongs;
                    case "Recently Played" -> recentlyPlayedSongs;
                    case "Manage Songs" -> filteredSongs;
                    default -> librarySongs;
                });
                updateTrackCount();
            }
            refreshAdminStatsIfVisible();
        } catch (Exception exception) {
            showError("Could not refresh the song library", exception);
        }
    }

    private void refreshAdminStatsIfVisible() {
        if ("Admin Dashboard".equals(activeView)) {
            refreshAdminStats();
        }
    }

    private void logout() {
        Dialog<ButtonType> confirmation = new Dialog<>();
        confirmation.setTitle("Log out");
        confirmation.setHeaderText(null);
        confirmation.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/musicplayer/music-player.css").toExternalForm());
        ButtonType stay = new ButtonType("Stay Logged In", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType logout = new ButtonType("Log Out", ButtonBar.ButtonData.OK_DONE);
        confirmation.getDialogPane().getButtonTypes().addAll(stay, logout);
        Label heading = new Label("Leaving so soon?");
        heading.getStyleClass().add("logout-dialog-title");
        Label message = new Label("Are you sure you want to log out of your Music Player account?");
        message.getStyleClass().add("logout-dialog-message");
        VBox content = new VBox(10, heading, message);
        content.getStyleClass().add("logout-dialog-content");
        confirmation.getDialogPane().setContent(content);
        confirmation.getDialogPane().getStyleClass().add("themed-dialog");
        Button stayButton = (Button) confirmation.getDialogPane().lookupButton(stay);
        stayButton.getStyleClass().add("secondary-button");
        Button logoutButton = (Button) confirmation.getDialogPane().lookupButton(logout);
        logoutButton.getStyleClass().add("danger-button");
        if (confirmation.showAndWait().orElse(stay) != logout) {
            return;
        }
        clearSessionData();
        showLoginView("");
    }

    private void clearSessionData() {
        activeSession = null;
        activeUserId = null;
        librarySongs.clear();
        filteredSongs.clear();
        playlistSongs.clear();
        likedSongs.clear();
        queuedSongs.clear();
        recentlyPlayedSongs.clear();
        recentEntries.clear();
        algorithmResultSongs.clear();
        savedPlaylists.clear();
        publicPlaylists.clear();
        userSummaries.clear();
        playlistSongCounts = Map.of();
        publicPlaylistSongCounts = Map.of();
        playlistCoverSongs = Map.of();
        greedyPlaylistSelection = List.of();
        currentSong = null;
        activePlaylist = null;
        playlist = null;
        playNextQueue = null;
        recentlyPlayedStack = null;
        likedSongsList = null;
        library = null;
        songBST = null;
        songGraph = null;
        navigationButtons.clear();
        dashboardStatValues.clear();
        if (currentTrackTitle != null) {
            currentTrackTitle.setText("Nothing selected");
        }
        if (currentTrackDetails != null) {
            currentTrackDetails.setText("Audio playback is not implemented");
        }
        if (statusLabel != null) {
            statusLabel.setText("");
        }
        currentTrackTitle = null;
        currentTrackDetails = null;
        statusLabel = null;
        sectionTitle = null;
        sectionDescription = null;
        trackCount = null;
        actionBar = null;
        pageContent = null;
        pageHeader = null;
        dashboardStatsCards = null;
        queuePreview = null;
        nowPlayingArtwork = null;
        bottomArtwork = null;
        nowPlayingTitle = null;
        nowPlayingArtist = null;
        nowPlayingDuration = null;
        bottomTrackTitle = null;
        bottomTrackArtist = null;
        nowLikeButton = null;
        bottomLikeButton = null;
        songTable = null;
        userTable = null;
        searchField = null;
        algorithmSelector = null;
        algorithmInput = null;
        playlistSelector = null;
        useGreedyPlanButton = null;
        adminStatsLabel = null;
        algorithmResultLabel = null;
    }

    private void showError(String title, Exception exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(exception.getMessage() == null
                ? "The operation failed. No success was reported." : exception.getMessage());
        alert.showAndWait();
    }

    private String databaseErrorMessage(SQLException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank()
                ? exception.getClass().getSimpleName()
                : message;
    }

    private Button createButton(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void applySearch(String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (normalizedQuery.isEmpty()) {
            filteredSongs.setAll(librarySongs);
        } else {
            filteredSongs.setAll(librarySongs.filtered(song ->
                    song.getSongName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                            || song.getArtistName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                            || song.getAlbumName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
            ));
        }
        updateTrackCount();
    }

    private void addSelectedToPlaylist() {
        Song selectedSong = getSelectedSong();
        if (selectedSong == null) {
            return;
        }
        if (activeUserId == null) {
            setStatus("Sign in before saving songs to a playlist.");
            return;
        }
        if (activePlaylist == null || activePlaylist.isPublic()) {
            choosePlaylistForSong(selectedSong);
            return;
        }
        if (containsSong(playlistSongs, selectedSong)) {
            setStatus(selectedSong.getSongName() + " is already in the playlist.");
            return;
        }

        if (!playlistDAO.addSong(activeSession, activePlaylist.playlistId(), selectedSong.getSongId())) {
            setStatus("Could not add the song to MySQL; the playlist was not changed.");
            return;
        }
        playlist.addSong(selectedSong);
        playlistSongs.add(selectedSong);
        Map<Integer, Integer> counts = new LinkedHashMap<>(playlistSongCounts);
        counts.put(activePlaylist.playlistId(), playlistSongs.size());
        playlistSongCounts = Map.copyOf(counts);
        if (playlistSongs.size() == 1) {
            Map<Integer, Song> coverSongs = new LinkedHashMap<>(playlistCoverSongs);
            coverSongs.put(activePlaylist.playlistId(), selectedSong);
            playlistCoverSongs = Map.copyOf(coverSongs);
        }
        setStatus("Added " + selectedSong.getSongName() + " to " + activePlaylist.playlistName() + ".");
        updateTrackCount();
    }

    private void choosePlaylistForSong(Song song) {
        PlaylistRecord destination = choosePersonalPlaylist();
        if (destination != null) {
            addSongsToPersonalPlaylist(destination, List.of(song));
        }
    }

    private void addSelectedToPersonalPlaylist() {
        Song selectedSong = getSelectedSong();
        if (selectedSong == null) {
            setStatus("Select a song from the public playlist first.");
            return;
        }
        choosePlaylistForSong(selectedSong);
    }

    private void bulkAddPublicSongs() {
        if (activePlaylist == null || !activePlaylist.isPublic() || playlistSongs.isEmpty()) {
            setStatus("Open a public playlist before adding its songs.");
            return;
        }
        PlaylistRecord destination = choosePersonalPlaylist();
        if (destination != null) {
            addSongsToPersonalPlaylist(destination, List.copyOf(playlistSongs));
        }
    }

    private PlaylistRecord choosePersonalPlaylist() {
        if (savedPlaylists.isEmpty()) {
            Alert createPrompt = new Alert(Alert.AlertType.CONFIRMATION);
            createPrompt.setTitle("Choose a destination");
            createPrompt.setHeaderText("You do not have a custom playlist yet.");
            createPrompt.setContentText("Create one now to save this song?");
            createPrompt.getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);
            createPrompt.getDialogPane().getStyleClass().add("themed-dialog");
            if (createPrompt.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return null;
            }
            return createPlaylistForTransfer();
        }
        ChoiceDialog<PlaylistRecord> picker = new ChoiceDialog<>(savedPlaylists.get(0), savedPlaylists);
        picker.setTitle("Add to your playlist");
        picker.setHeaderText("Choose one of your private playlists");
        picker.setContentText("Destination:");
        picker.getDialogPane().getStyleClass().add("themed-dialog");
        return picker.showAndWait().orElse(null);
    }

    private PlaylistRecord createPlaylistForTransfer() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create playlist");
        dialog.setHeaderText("Create a private playlist");
        dialog.setContentText("Playlist name:");
        dialog.getDialogPane().getStyleClass().add("themed-dialog");
        String name = dialog.showAndWait().orElse("").trim();
        if (name.isEmpty()) {
            return null;
        }
        PlaylistRecord created = playlistDAO.createPlaylist(activeSession, name);
        if (created == null) {
            setStatus("Could not create the playlist in MySQL.");
            return null;
        }
        savedPlaylists.add(created);
        Map<Integer, Integer> counts = new LinkedHashMap<>(playlistSongCounts);
        counts.put(created.playlistId(), 0);
        playlistSongCounts = Map.copyOf(counts);
        return created;
    }

    private void addSongsToPersonalPlaylist(PlaylistRecord destination, List<Song> songs) {
        if (destination.isPublic()) {
            setStatus("Public playlists cannot be modified by user accounts.");
            return;
        }
        try {
            PlaylistAddResult result = playlistDAO.addSongsToPlaylist(
                    activeSession, destination.playlistId(), songs);
            playlistSongCounts = playlistDAO.getPlaylistSongCounts(activeSession);
            if (!songs.isEmpty() && result.insertedCount() > 0) {
                playlistCoverSongs = playlistDAO.getPlaylistCoverSongs(activeSession);
            }
            if (activePlaylist != null && !activePlaylist.isPublic()
                    && activePlaylist.playlistId() == destination.playlistId()) {
                loadSavedPlaylist(destination);
                showView("Playlist");
            } else if (activeView.equals("Playlists") || activeView.equals("Home")) {
                showView(activeView);
            }
            if (result.insertedCount() == 0) {
                setStatus("All selected songs are already in " + destination.playlistName() + ".");
            } else {
                setStatus("Added " + result.insertedCount() + " song(s) to "
                        + destination.playlistName() + "."
                        + (result.alreadyPresentCount() > 0
                        ? " Skipped " + result.alreadyPresentCount() + " duplicate(s)." : ""));
            }
        } catch (Exception exception) {
            showError("Could not add songs to your playlist", exception);
        }
    }

    private void removeSelectedFromPlaylist() {
        Song selectedSong = getSelectedSong();
        if (selectedSong == null) {
            return;
        }
        if (activeUserId == null || activePlaylist == null) {
            setStatus("Select a saved playlist first.");
            return;
        }
        if (!playlistDAO.removeSong(activeSession, activePlaylist.playlistId(), selectedSong.getSongId())) {
            setStatus("Could not remove the song from MySQL; the playlist was not changed.");
            return;
        }
        if (playlist.removeSong(selectedSong.getSongId())) {
            playlistSongs.removeIf(song -> song.getSongId() == selectedSong.getSongId());
            Map<Integer, Integer> counts = new LinkedHashMap<>(playlistSongCounts);
            counts.put(activePlaylist.playlistId(), playlistSongs.size());
            playlistSongCounts = Map.copyOf(counts);
            Map<Integer, Song> coverSongs = new LinkedHashMap<>(playlistCoverSongs);
            if (playlistSongs.isEmpty()) {
                coverSongs.remove(activePlaylist.playlistId());
            } else {
                coverSongs.put(activePlaylist.playlistId(), playlistSongs.get(0));
            }
            playlistCoverSongs = Map.copyOf(coverSongs);
            setStatus("Removed " + selectedSong.getSongName() + " from " + activePlaylist.playlistName() + ".");
            updateTrackCount();
        }
    }

    private void addSelectedToQueue() {
        Song selectedSong = getSelectedSong();
        if (selectedSong == null) {
            return;
        }
        addSongToQueue(selectedSong);
    }

    private void advanceQueue() {
        Song nextSong = playNextQueue.peek();
        if (nextSong == null) {
            setStatus("The Play Next queue is empty.");
            return;
        }
        if (!markAsPlayed(nextSong)) {
            return;
        }
        playNextQueue.dequeue();
        queuedSongs.remove(0);
        setStatus("Selected " + nextSong.getSongName()
                + " and saved it to history. Audio playback is not implemented.");
        updateQueuePreview();
        updateTrackCount();
    }

    private void likeSelectedSong() {
        Song selectedSong = getSelectedSong();
        if (selectedSong != null) {
            toggleLike(selectedSong);
        }
    }

    private void unlikeSelectedSong() {
        Song selectedSong = getSelectedSong();
        if (selectedSong == null || !likedSongsList.isLiked(selectedSong.getSongId())) {
            return;
        }
        toggleLike(selectedSong);
    }

    private void markSelectedAsPlayed() {
        Song selectedSong = songTable == null ? null : songTable.getSelectionModel().getSelectedItem();
        if (selectedSong == null && historyTable != null) {
            RecentlyPlayedEntry selectedEntry = historyTable.getSelectionModel().getSelectedItem();
            selectedSong = selectedEntry == null ? null : selectedEntry.song();
        }
        if (selectedSong == null) {
            selectedSong = currentSong;
        }
        if (selectedSong != null && markAsPlayed(selectedSong)) {
            setStatus("Saved " + selectedSong.getSongName()
                    + " to listening history. Audio playback is not implemented.");
        }
    }

    private boolean markAsPlayed(Song song) {
        Song librarySong = songBST.search(song.getSongId());
        if (librarySong == null) {
            setStatus("That song is not in the loaded library.");
            return false;
        }
        try {
            recentEntries.add(0, recentlyPlayedDAO.record(activeSession, librarySong));
        } catch (Exception exception) {
            showError("Could not save recently played history", exception);
            return false;
        }
        if (playlist != null) {
            playlist.selectSong(librarySong.getSongId());
        }
        recentlyPlayedStack.push(librarySong);
        recentlyPlayedSongs.add(0, librarySong);
        currentSong = librarySong;
        updateCurrentTrackUI(librarySong);
        if (activeView.equals("Home")) {
            showView("Home");
        }
        return true;
    }

    private void selectPreviousTrack() {
        selectAdjacentTrack(-1);
    }

    private void selectNextTrack() {
        selectAdjacentTrack(1);
    }

    private void selectAdjacentTrack(int direction) {
        List<Song> source = playlistSongs.isEmpty() ? librarySongs : playlistSongs;
        if (source.isEmpty()) {
            setStatus("There are no songs available to select.");
            return;
        }
        int currentIndex = -1;
        if (currentSong != null) {
            for (int index = 0; index < source.size(); index++) {
                if (source.get(index).getSongId() == currentSong.getSongId()) {
                    currentIndex = index;
                    break;
                }
            }
        }
        int nextIndex = currentIndex < 0
                ? (direction > 0 ? 0 : source.size() - 1)
                : Math.floorMod(currentIndex + direction, source.size());
        Song nextSong = source.get(nextIndex);
        if (markAsPlayed(nextSong)) {
            setStatus("Selected " + nextSong.getSongName()
                    + ". Audio playback is not implemented.");
        }
    }

    private void playSong(Song song) {
        if (song != null && markAsPlayed(song)) {
            setStatus("Selected " + song.getSongName()
                    + " and saved it to history. Audio playback is not implemented.");
        }
    }

    private void addSongToQueue(Song song) {
        if (song == null || playNextQueue == null) {
            return;
        }
        playNextQueue.enqueue(song);
        queuedSongs.add(song);
        updateQueuePreview();
        setStatus("Added " + song.getSongName() + " to Play Next.");
        updateTrackCount();
    }

    private void removeSelectedFromQueue() {
        Song selected = getSelectedSong();
        if (selected == null || !playNextQueue.removeFirst(selected.getSongId())) {
            setStatus("The selected track could not be removed from the queue.");
            return;
        }
        for (int index = 0; index < queuedSongs.size(); index++) {
            if (queuedSongs.get(index).getSongId() == selected.getSongId()) {
                queuedSongs.remove(index);
                break;
            }
        }
        updateQueuePreview();
        setStatus("Removed " + selected.getSongName() + " from Play Next.");
        updateTrackCount();
    }

    private void clearQueue() {
        if (playNextQueue == null) {
            return;
        }
        playNextQueue.clear();
        queuedSongs.clear();
        updateQueuePreview();
        setStatus("Cleared the Play Next queue.");
        updateTrackCount();
    }

    private void toggleLike(Song song) {
        toggleLike(song, null);
    }

    private void toggleLike(Song song, Button sourceButton) {
        if (song == null || activeSession == null || likedSongsList == null) {
            return;
        }
        if (likedSongsList.isLiked(song.getSongId())) {
            if (!likedSongsDAO.removeLikedSong(activeSession, song.getSongId())) {
                setStatus("Could not remove this like from MySQL.");
                return;
            }
            likedSongsList.unlikeSong(song.getSongId());
            likedSongs.removeIf(item -> item.getSongId() == song.getSongId());
            setStatus("Unliked " + song.getSongName() + ".");
        } else {
            if (!likedSongsDAO.addLikedSong(activeSession, song.getSongId())) {
                setStatus("Could not save this like to MySQL.");
                return;
            }
            likedSongsList.likeSong(song);
            likedSongs.add(song);
            setStatus("Saved " + song.getSongName() + " to Liked Songs.");
        }
        updateLikeButtons();
        if (sourceButton != null) {
            animateLikeFeedback(sourceButton);
        }
        if ("Home".equals(activeView)) {
            showView("Home");
        } else {
            updateTrackCount();
        }
    }

    private void updateLikeButtons() {
        boolean liked = currentSong != null && likedSongsList != null
                && likedSongsList.isLiked(currentSong.getSongId());
        updateLikeButton(nowLikeButton, liked);
        updateLikeButton(bottomLikeButton, liked);
        if (songTable != null) {
            songTable.refresh();
        }
    }

    private void updateLikeButton(Button button, boolean liked) {
        if (button == null) {
            return;
        }
        button.setText(liked ? "♥" : "♡");
        button.getStyleClass().remove("liked");
        if (liked) {
            button.getStyleClass().add("liked");
        }
    }

    private void animateLikeFeedback(Button button) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(140), button);
        pulse.setFromX(1);
        pulse.setFromY(1);
        pulse.setToX(1.18);
        pulse.setToY(1.18);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.setOnFinished(event -> {
            button.setScaleX(1);
            button.setScaleY(1);
        });
        pulse.play();
    }

    private void updateCurrentTrackUI(Song song) {
        if (song == null) {
            return;
        }
        currentTrackTitle.setText(song.getSongName());
        currentTrackDetails.setText(song.getArtistName() + "  ·  " + song.getAlbumName());
        nowPlayingTitle.setText(song.getSongName());
        nowPlayingArtist.setText(song.getArtistName());
        nowPlayingDuration.setText(song.getDuration());
        loadArtwork(nowPlayingArtwork, song);
        loadArtwork(bottomArtwork, song);
        updateLikeButtons();
    }

    private void updateQueuePreview() {
        if (queuePreview == null) {
            return;
        }
        queuePreview.getChildren().clear();
        if (queuedSongs.isEmpty()) {
            Label empty = new Label("Queue is empty");
            empty.getStyleClass().add("card-subtitle");
            queuePreview.getChildren().add(empty);
            return;
        }
        for (Song song : queuedSongs.stream().limit(4).toList()) {
            Label title = new Label(song.getSongName());
            title.getStyleClass().add("queue-preview-title");
            Label artist = new Label(song.getArtistName());
            artist.getStyleClass().add("queue-preview-artist");
            queuePreview.getChildren().add(new VBox(2, title, artist));
        }
        if (queuedSongs.size() > 4) {
            Label more = new Label("+" + (queuedSongs.size() - 4) + " more");
            more.getStyleClass().add("card-subtitle");
            queuePreview.getChildren().add(more);
        }
    }

    private void showAlgorithmSaveSuccess() {
        setStatus("Saved " + greedyPlaylistSelection.size() + " songs to "
                + activePlaylist.playlistName() + ".");
    }

    private Song getSelectedSong() {
        Song selectedSong = songTable.getSelectionModel().getSelectedItem();
        if (selectedSong == null) {
            setStatus("Select a song first.");
        }
        return selectedSong;
    }

    private boolean containsSong(List<Song> songs, Song target) {
        return songs.stream().anyMatch(song -> song.getSongId() == target.getSongId());
    }

    private void updateSelectionStatus(Song selectedSong) {
        if (selectedSong != null) {
            setStatus("Selected " + selectedSong.getSongName() + " by " + selectedSong.getArtistName() + ".");
        }
    }

    private void updateTrackCount() {
        if (trackCount == null || songTable == null) {
            return;
        }
        trackCount.setText(String.format(Locale.ROOT, "%02d TRACKS", songTable.getItems().size()));
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
