package com.musicplayer.services;

import com.musicplayer.model.Song;
import javafx.application.Platform;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ArtworkService implements AutoCloseable {

    private static final Logger LOGGER = Logger.getLogger(ArtworkService.class.getName());
    private static final int MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    private static final Pattern RESULT_OBJECT = Pattern.compile("\\{([^{}]*)}");
    private static final Pattern ARTWORK_URL = Pattern.compile(
            "\"artworkUrl\\d+\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    private final Path cacheDirectory = Paths.get(
            System.getProperty("user.home"), ".musicplayer", "artwork");
    private final ExecutorService executor = Executors.newFixedThreadPool(3, task -> {
        Thread thread = new Thread(task, "music-artwork-loader");
        thread.setDaemon(true);
        return thread;
    });
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final Map<String, CompletableFuture<Path>> downloads = new ConcurrentHashMap<>();

    public void loadArtwork(Song song, Consumer<Image> completion) {
        String key = song.getArtistName() + "\n" + song.getSongName();
        load("song-v2:" + key, () -> findSongArtwork(song), completion);
    }

    public void loadRemoteImage(String url, Consumer<Image> completion) {
        load("url:" + url, () -> downloadImage(url, url), completion);
    }

    private void load(String key, ImageSource source, Consumer<Image> completion) {
        downloads.computeIfAbsent(key, ignored -> CompletableFuture.supplyAsync(source::load, executor))
                .handle((path, failure) -> {
                    if (failure != null) {
                        LOGGER.log(Level.FINE, "Optional artwork could not be loaded.", failure);
                    }
                    return path;
                })
                .thenAccept(path -> {
                    if (Platform.isFxApplicationThread()) {
                        completion.accept(toImage(path));
                    } else {
                        Platform.runLater(() -> completion.accept(toImage(path)));
                    }
                });
    }

    private Image toImage(Path path) {
        if (path == null || !Files.isRegularFile(path)) {
            return null;
        }
        return new Image(path.toUri().toString(), true);
    }

    private Path findSongArtwork(Song song) {
        String key = "song-v2:" + song.getArtistName() + "\n" + song.getSongName();
        Path cached = cachePath(key);
        if (Files.isRegularFile(cached)) {
            return cached;
        }
        String term = URLEncoder.encode(
                song.getSongName() + " " + song.getArtistName(), StandardCharsets.UTF_8);
        String searchUrl = "https://itunes.apple.com/search?term=" + term + "&entity=song&limit=10";
        String response = getText(searchUrl);
        if (response == null) {
            return null;
        }
        String artworkUrl = chooseArtworkUrl(response, song.getSongName(), song.getArtistName());
        return artworkUrl == null ? null : downloadBestArtwork(artworkUrl, key);
    }

    private Path downloadBestArtwork(String artworkUrl, String key) {
        List<String> candidates = new ArrayList<>();
        Matcher dimensions = Pattern.compile("\\d{2,4}x\\d{2,4}bb").matcher(artworkUrl);
        if (dimensions.find()) {
            String dimensionToken = dimensions.group();
            int position = dimensions.start();
            candidates.add(artworkUrl.substring(0, position) + "1000x1000bb"
                    + artworkUrl.substring(position + dimensionToken.length()));
            candidates.add(artworkUrl.substring(0, position) + "600x600bb"
                    + artworkUrl.substring(position + dimensionToken.length()));
        }
        candidates.add(artworkUrl);

        byte[] bestBytes = null;
        long bestPixels = -1;
        for (String candidate : candidates.stream().distinct().toList()) {
            try {
                HttpResponse<byte[]> response = httpClient.send(
                        HttpRequest.newBuilder(URI.create(candidate))
                                .timeout(Duration.ofSeconds(12))
                                .header("User-Agent", "MusicPlayerDS/1.0")
                                .GET()
                                .build(),
                        HttpResponse.BodyHandlers.ofByteArray());
                String contentType = response.headers().firstValue("Content-Type").orElse("");
                byte[] bytes = response.body();
                if (response.statusCode() < 200 || response.statusCode() >= 300
                        || !contentType.toLowerCase(java.util.Locale.ROOT).startsWith("image/")
                        || bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
                    continue;
                }
                java.awt.image.BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(bytes));
                if (decoded == null || !isUsableResolution(decoded.getWidth(), decoded.getHeight())) {
                    continue;
                }
                long pixels = (long) decoded.getWidth() * decoded.getHeight();
                if (pixels > bestPixels) {
                    bestPixels = pixels;
                    bestBytes = bytes;
                }
            } catch (IOException exception) {
                LOGGER.log(Level.FINE, "Artwork resolution variant could not be loaded.", exception);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                LOGGER.log(Level.FINE, "Artwork download was interrupted.", exception);
                break;
            } catch (IllegalArgumentException exception) {
                LOGGER.log(Level.FINE, "Artwork URL was invalid.", exception);
            }
        }
        if (bestBytes == null) {
            return null;
        }
        try {
            Files.createDirectories(cacheDirectory);
            Path destination = cachePath(key);
            Files.write(destination, bestBytes);
            return destination;
        } catch (IOException exception) {
            LOGGER.log(Level.FINE, "Artwork cache could not be written.", exception);
            return null;
        }
    }

    private String getText(String url) {
        try {
            HttpResponse<String> response = httpClient.send(
                    HttpRequest.newBuilder(URI.create(url))
                            .timeout(Duration.ofSeconds(8))
                            .header("User-Agent", "MusicPlayerDS/1.0")
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return response.statusCode() >= 200 && response.statusCode() < 300
                    ? response.body() : null;
        } catch (IOException exception) {
            LOGGER.log(Level.FINE, "Artwork search request failed.", exception);
            return null;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.FINE, "Artwork search request was interrupted.", exception);
            return null;
        } catch (IllegalArgumentException exception) {
            LOGGER.log(Level.FINE, "Artwork search URL was invalid.", exception);
            return null;
        }
    }

    private Path downloadImage(String url, String key) {
        Path destination = cachePath(key);
        if (Files.isRegularFile(destination)) {
            return destination;
        }
        try {
            HttpResponse<byte[]> response = httpClient.send(
                    HttpRequest.newBuilder(URI.create(url))
                            .timeout(Duration.ofSeconds(12))
                            .header("User-Agent", "MusicPlayerDS/1.0")
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            String contentType = response.headers().firstValue("Content-Type").orElse("");
            byte[] bytes = response.body();
            if (response.statusCode() < 200 || response.statusCode() >= 300
                    || !contentType.toLowerCase(java.util.Locale.ROOT).startsWith("image/")
                    || bytes.length == 0 || bytes.length > MAX_IMAGE_BYTES) {
                return null;
            }
            Files.createDirectories(cacheDirectory);
            Files.write(destination, bytes);
            return destination;
        } catch (IOException exception) {
            LOGGER.log(Level.FINE, "Artwork download failed.", exception);
            return null;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.FINE, "Artwork download was interrupted.", exception);
            return null;
        } catch (IllegalArgumentException exception) {
            LOGGER.log(Level.FINE, "Artwork URL was invalid.", exception);
            return null;
        }
    }

    private Path cachePath(String key) {
        return cacheDirectory.resolve(sha256(key) + ".img");
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime.", exception);
        }
    }

    static String chooseArtworkUrl(String json, String title, String artist) {
        String normalizedTitle = normalize(title);
        String normalizedArtist = normalize(artist);
        List<ArtworkMatch> matches = new ArrayList<>();
        Matcher objects = RESULT_OBJECT.matcher(json);
        while (objects.find()) {
            String object = objects.group(1);
            String trackName = jsonField(object, "trackName");
            String artistName = jsonField(object, "artistName");
            Matcher artwork = ARTWORK_URL.matcher(object);
            if (trackName == null || artistName == null || !artwork.find()) {
                continue;
            }

            String candidateTitle = normalize(trackName);
            if (!candidateTitle.equals(normalizedTitle)
                    || !normalize(artistName).equals(normalizedArtist)) {
                continue;
            }
            String selectedArtworkUrl = null;
            int selectedResolution = 0;
            do {
                String url = unescapeJson(artwork.group(1));
                Matcher dimensions = Pattern.compile("(\\d{2,4})x(\\d{2,4})bb").matcher(url);
                int resolution = dimensions.find()
                        ? Integer.parseInt(dimensions.group(1)) * Integer.parseInt(dimensions.group(2))
                        : 0;
                if (selectedArtworkUrl == null || resolution > selectedResolution) {
                    selectedArtworkUrl = url;
                    selectedResolution = resolution;
                }
            } while (artwork.find());
            if (selectedArtworkUrl != null) {
                matches.add(new ArtworkMatch(selectedResolution, selectedArtworkUrl));
            }
        }
        return matches.stream()
                .max(java.util.Comparator.comparingInt(ArtworkMatch::resolution))
                .map(ArtworkMatch::url)
                .orElse(null);
    }

    static boolean isUsableResolution(int width, int height) {
        return width >= 300 && height >= 300;
    }

    private static String jsonField(String object, String field) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(field)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(object);
        return matcher.find() ? unescapeJson(matcher.group(1)) : null;
    }

    private static String normalize(String value) {
        return value.toLowerCase(java.util.Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }

    private static String unescapeJson(String value) {
        StringBuilder result = new StringBuilder(value.length());
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character != '\\' || index + 1 >= value.length()) {
                result.append(character);
                continue;
            }
            char escaped = value.charAt(++index);
            switch (escaped) {
                case '"', '\\', '/' -> result.append(escaped);
                case 'b' -> result.append('\b');
                case 'f' -> result.append('\f');
                case 'n' -> result.append('\n');
                case 'r' -> result.append('\r');
                case 't' -> result.append('\t');
                case 'u' -> {
                    if (index + 4 < value.length()) {
                        result.append((char) Integer.parseInt(value.substring(index + 1, index + 5), 16));
                        index += 4;
                    }
                }
                default -> result.append(escaped);
            }
        }
        return result.toString();
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }

    private interface ImageSource {
        Path load();
    }

    private record ArtworkMatch(int resolution, String url) {
    }
}
