package com.iamfaizankhalid.hysabkytab.helper;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Xml;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.SplashActivity;
import com.iamfaizankhalid.hysabkytab.receiver.UpdateActionReceiver;
import com.iamfaizankhalid.hysabkytab.worker.UpdateCheckWorker;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONArray;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;

/**
 * Checks the public GitHub releases feed for a newer Hysab Kytab APK, downloads it in the
 * background when automatic updates are enabled, and keeps the downloaded file until it is
 * installed, skipped, or replaced by a newer release.
 */
public final class UpdateManager {
    private static final String TAG = "HysabKytabUpdate";
    private static final String PREFS = "hysabkytab_updates";
    private static final String OWNER = "IamFaizanKhalid";
    private static final String REPO = "HysabKytab";
    private static final String API_URL = "https://api.github.com/repos/" + OWNER + "/" + REPO + "/releases?per_page=10";
    private static final String ATOM_URL = "https://github.com/" + OWNER + "/" + REPO + "/releases.atom";
    private static final String RELEASES_URL = "https://github.com/" + OWNER + "/" + REPO + "/releases";
    private static final String DOWNLOAD_BASE = "https://github.com/" + OWNER + "/" + REPO + "/releases/download";
    private static final String USER_AGENT = "HysabKytab-Android";
    private static final long AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L;

    private static final String KEY_AUTO = "auto_updates";
    private static final String KEY_SKIPPED = "skipped_version";
    private static final String KEY_POSTPONED = "postponed_version";
    private static final String KEY_DOWNLOADED = "downloaded_version";
    private static final String KEY_NOTIFIED = "notified_version";
    private static final String KEY_LAST_AUTO_CHECK = "last_auto_check_ms";
    private static final String KEY_NOTIFICATION_ASKED = "notification_permission_asked";
    private static final String BACKGROUND_CHECK_WORK = "hysab-daily-update-check";

    public static final String EXTRA_VERSION = "com.iamfaizankhalid.hysabkytab.extra.UPDATE_VERSION";
    public static final String ACTION_OPEN_UPDATE = "com.iamfaizankhalid.hysabkytab.action.OPEN_UPDATE";
    public static final String ACTION_INSTALL_UPDATE = "com.iamfaizankhalid.hysabkytab.action.INSTALL_UPDATE";
    public static final String ACTION_UPDATE_LATER = "com.iamfaizankhalid.hysabkytab.action.UPDATE_LATER";
    public static final String ACTION_UPDATE_SKIP = "com.iamfaizankhalid.hysabkytab.action.UPDATE_SKIP";
    public static final int NOTIFICATION_ID = 2;
    private static final String CHANNEL_ID = "updates";

    public enum Phase {
        IDLE,
        CHECKING,
        AVAILABLE,
        DOWNLOADING,
        READY,
        UP_TO_DATE,
        ERROR
    }

    public enum ResultType {
        AVAILABLE,
        READY,
        UP_TO_DATE,
        ERROR,
        BUSY
    }

    public static final class Release {
        public final String versionName;
        public final String tag;
        public final String assetName;
        public final String downloadUrl;
        public final String pageUrl;

        Release(String versionName, String tag, String assetName, String downloadUrl, String pageUrl) {
            this.versionName = versionName;
            this.tag = tag;
            this.assetName = assetName;
            this.downloadUrl = downloadUrl;
            this.pageUrl = pageUrl;
        }
    }

    public static final class CheckResult {
        public final ResultType type;
        public final Release release;
        public final String version;
        public final String message;

        private CheckResult(ResultType type, Release release, String version, String message) {
            this.type = type;
            this.release = release;
            this.version = version;
            this.message = message;
        }

        static CheckResult available(Release release) {
            return new CheckResult(ResultType.AVAILABLE, release, release.versionName, null);
        }

        static CheckResult ready(Release release) {
            return new CheckResult(ResultType.READY, release, release.versionName, null);
        }

        static CheckResult upToDate(String version) {
            return new CheckResult(ResultType.UP_TO_DATE, null, version, null);
        }

        static CheckResult error(String message) {
            return new CheckResult(ResultType.ERROR, null, null, message);
        }

        static CheckResult busy() {
            return new CheckResult(ResultType.BUSY, null, null, null);
        }
    }

    public interface Callback {
        void onResult(CheckResult result);
    }

    private static volatile Phase phase = Phase.IDLE;
    private static volatile String phaseVersion;
    private static volatile String phaseMessage;
    private static final AtomicBoolean busy = new AtomicBoolean(false);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private UpdateManager() {
    }

    public static boolean isBusy() {
        return busy.get();
    }

    public static Phase getPhase() {
        return phase;
    }

    public static String getPhaseVersion() {
        return phaseVersion;
    }

    public static String getPhaseMessage() {
        return phaseMessage;
    }

    // ---------------------------------------------------------------------------------------------
    // Preferences
    // ---------------------------------------------------------------------------------------------

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isAutoUpdateEnabled(Context context) {
        return prefs(context).getBoolean(KEY_AUTO, true);
    }

    public static void setAutoUpdateEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_AUTO, enabled).commit();
        syncBackgroundCheckSchedule(context);
    }

    public static void syncBackgroundCheckSchedule(Context context) {
        Context app = context.getApplicationContext();
        if (!isAutoUpdateEnabled(app)) {
            cancelBackgroundCheck(app);
            return;
        }
        try {
            Constraints constraints = new Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build();
            PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                    UpdateCheckWorker.class, 1, TimeUnit.DAYS)
                    .setInitialDelay(1, TimeUnit.DAYS)
                    .setConstraints(constraints)
                    .build();
            WorkManager.getInstance(app).enqueueUniquePeriodicWork(
                    BACKGROUND_CHECK_WORK, ExistingPeriodicWorkPolicy.KEEP, request);
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to schedule background update check", throwable);
        }
    }

    public static void cancelBackgroundCheck(Context context) {
        try {
            WorkManager.getInstance(context.getApplicationContext())
                    .cancelUniqueWork(BACKGROUND_CHECK_WORK);
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to cancel background update check", throwable);
        }
    }

    public static boolean shouldRequestNotificationPermission(Context context) {
        if (Build.VERSION.SDK_INT < 33) {
            return false;
        }
        Context app = context.getApplicationContext();
        if (!isAutoUpdateEnabled(app)) {
            return false;
        }
        if (ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return !prefs(app).getBoolean(KEY_NOTIFICATION_ASKED, false);
    }

    public static void markNotificationPermissionAsked(Context context) {
        prefs(context.getApplicationContext()).edit()
                .putBoolean(KEY_NOTIFICATION_ASKED, true)
                .commit();
    }

    public static String skippedVersion(Context context) {
        return prefs(context).getString(KEY_SKIPPED, null);
    }

    public static String postponedVersion(Context context) {
        return prefs(context).getString(KEY_POSTPONED, null);
    }

    public static void clearPostponed(Context context) {
        prefs(context.getApplicationContext()).edit().remove(KEY_POSTPONED).commit();
    }

    public static String currentVersion(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            String version = info.versionName;
            if (version != null && !version.trim().isEmpty()) {
                return version;
            }
        } catch (PackageManager.NameNotFoundException exception) {
            Log.w(TAG, "Unable to read current version", exception);
        }
        return "0";
    }

    public static File updateFile(Context context) {
        return new File(new File(context.getApplicationContext().getFilesDir(), "updates"), "update.apk");
    }

    private static File partFile(Context context) {
        return new File(new File(context.getApplicationContext().getFilesDir(), "updates"), "update.apk.part");
    }

    public static boolean canInstallPackages(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                || context.getPackageManager().canRequestPackageInstalls();
    }

    // ---------------------------------------------------------------------------------------------
    // Public state helpers
    // ---------------------------------------------------------------------------------------------

    public static void cleanupAfterInstall(Context context) {
        Context app = context.getApplicationContext();
        SharedPreferences preferences = prefs(app);
        String current = currentVersion(app);
        String downloaded = preferences.getString(KEY_DOWNLOADED, null);
        if (downloaded != null && compareVersions(current, downloaded) >= 0) {
            updateFile(app).delete();
            partFile(app).delete();
            SharedPreferences.Editor editor = preferences.edit()
                    .remove(KEY_DOWNLOADED)
                    .remove(KEY_NOTIFIED)
                    .remove(KEY_POSTPONED);
            String skipped = preferences.getString(KEY_SKIPPED, null);
            if (skipped != null && compareVersions(current, skipped) >= 0) {
                editor.remove(KEY_SKIPPED);
            }
            editor.commit();
            if (phase == Phase.READY && downloaded.equals(phaseVersion)) {
                phase = Phase.IDLE;
                phaseVersion = null;
                phaseMessage = null;
            }
        } else if (downloaded != null && !updateFile(app).exists()) {
            preferences.edit().remove(KEY_DOWNLOADED).remove(KEY_NOTIFIED).commit();
            if (phase == Phase.READY && downloaded.equals(phaseVersion)) {
                phase = Phase.IDLE;
                phaseVersion = null;
            }
        }
    }

    /** Restores a previously downloaded APK into the in-memory UI state. */
    public static void loadReadyIfNeeded(Context context) {
        if (busy.get()) {
            return;
        }
        Context app = context.getApplicationContext();
        cleanupAfterInstall(app);
        String downloaded = prefs(app).getString(KEY_DOWNLOADED, null);
        if (downloaded != null && updateFile(app).exists()) {
            if (phase != Phase.READY || !downloaded.equals(phaseVersion)) {
                phase = Phase.READY;
                phaseVersion = downloaded;
                phaseMessage = null;
            }
        } else if (phase == Phase.READY) {
            phase = Phase.IDLE;
            phaseVersion = null;
        }
    }

    public static Release readyRelease(Context context) {
        Context app = context.getApplicationContext();
        String version = prefs(app).getString(KEY_DOWNLOADED, null);
        if (version == null || !updateFile(app).exists()) {
            return null;
        }
        return new Release(version, "v" + version, "update.apk", "", RELEASES_URL);
    }

    public static void maybeAutoCheck(Context context) {
        maybeAutoCheck(context, false);
    }

    public static void maybeAutoCheck(Context context, boolean force) {
        Context app = context.getApplicationContext();
        syncBackgroundCheckSchedule(app);
        if (!isAutoUpdateEnabled(app) || busy.get()) {
            return;
        }
        cleanupAfterInstall(app);
        Release ready = readyRelease(app);
        if (ready != null
                && (phase != Phase.READY || !ready.versionName.equals(phaseVersion))) {
            phase = Phase.READY;
            phaseVersion = ready.versionName;
            phaseMessage = null;
        }
        long now = System.currentTimeMillis();
        long last = prefs(app).getLong(KEY_LAST_AUTO_CHECK, 0L);
        if (!force && now >= last && now - last < AUTO_CHECK_INTERVAL_MS) {
            return;
        }
        prefs(app).edit().putLong(KEY_LAST_AUTO_CHECK, now).commit();
        checkForUpdates(app, null);
    }

    // ---------------------------------------------------------------------------------------------
    // Check and download
    // ---------------------------------------------------------------------------------------------

    /** Runs a silent foreground-style check synchronously on a background worker thread. */
    public static void runBackgroundCheck(Context context) {
        final Context app = context.getApplicationContext();
        if (!isAutoUpdateEnabled(app) || !busy.compareAndSet(false, true)) {
            return;
        }
        prefs(app).edit().putLong(KEY_LAST_AUTO_CHECK, System.currentTimeMillis()).commit();
        phase = Phase.CHECKING;
        phaseVersion = null;
        phaseMessage = null;
        try {
            CheckResult result = doCheck(app, true, true);
            if (result.type == ResultType.ERROR) {
                restoreReadyOrIdle(app);
            }
        } catch (Throwable throwable) {
            Log.w(TAG, "Background update check failed", throwable);
            restoreReadyOrIdle(app);
        } finally {
            busy.set(false);
        }
    }

    public static void checkForUpdates(Context context, final Callback callback) {
        final Context app = context.getApplicationContext();
        if (!busy.compareAndSet(false, true)) {
            if (callback != null) {
                mainHandler.post(() -> callback.onResult(CheckResult.busy()));
            }
            return;
        }
        phase = Phase.CHECKING;
        phaseVersion = null;
        phaseMessage = null;

        Thread worker = new Thread(() -> {
            CheckResult result;
            try {
                result = doCheck(app, callback == null, callback == null);
            } catch (Throwable throwable) {
                Log.w(TAG, "Update check failed", throwable);
                String message = friendlyError(throwable);
                if (!restoreReadyIfAvailable(app)) {
                    phase = Phase.ERROR;
                    phaseMessage = message;
                }
                result = CheckResult.error(message);
            } finally {
                busy.set(false);
            }
            if (callback != null) {
                final CheckResult finalResult = result;
                mainHandler.post(() -> callback.onResult(finalResult));
            }
        }, "hysab-update-check");
        worker.start();
    }

    public static void downloadRelease(Context context, final Release release, final Callback callback) {
        final Context app = context.getApplicationContext();
        if (!busy.compareAndSet(false, true)) {
            if (callback != null) {
                mainHandler.post(() -> callback.onResult(CheckResult.busy()));
            }
            return;
        }
        phase = Phase.DOWNLOADING;
        phaseVersion = release.versionName;
        phaseMessage = null;

        Thread worker = new Thread(() -> {
            CheckResult result;
            try {
                result = downloadInternal(app, release, callback == null);
            } catch (Throwable throwable) {
                Log.w(TAG, "Update download failed", throwable);
                String message = friendlyError(throwable);
                partFile(app).delete();
                updateFile(app).delete();
                prefs(app).edit().remove(KEY_DOWNLOADED).remove(KEY_NOTIFIED).commit();
                phase = Phase.ERROR;
                phaseMessage = message;
                result = CheckResult.error(message);
            } finally {
                busy.set(false);
            }
            if (callback != null) {
                final CheckResult finalResult = result;
                mainHandler.post(() -> callback.onResult(finalResult));
            }
        }, "hysab-update-download");
        worker.start();
    }

    private static boolean restoreReadyIfAvailable(Context app) {
        Release existing = readyRelease(app);
        if (existing == null) {
            return false;
        }
        phase = Phase.READY;
        phaseVersion = existing.versionName;
        phaseMessage = null;
        return true;
    }

    private static void restoreReadyOrIdle(Context app) {
        if (!restoreReadyIfAvailable(app)) {
            phase = Phase.IDLE;
            phaseVersion = null;
            phaseMessage = null;
        }
    }

    private static CheckResult doCheck(Context app, boolean notifyOnReady, boolean respectSkipped) {
        cleanupAfterInstall(app);
        String current = currentVersion(app);
        Release latest = fetchLatestRelease(current);
        if (latest == null || compareVersions(latest.versionName, current) <= 0) {
            Release existing = readyRelease(app);
            if (existing != null && compareVersions(existing.versionName, current) > 0) {
                phase = Phase.READY;
                phaseVersion = existing.versionName;
                phaseMessage = null;
                return CheckResult.ready(existing);
            }
            phase = Phase.UP_TO_DATE;
            phaseVersion = current;
            phaseMessage = null;
            return CheckResult.upToDate(current);
        }

        String skipped = skippedVersion(app);
        if (respectSkipped && skipped != null && compareVersions(latest.versionName, skipped) == 0) {
            discardDownloaded(app);
            phase = Phase.UP_TO_DATE;
            phaseVersion = current;
            phaseMessage = null;
            return CheckResult.upToDate(current);
        }

        Release existing = readyRelease(app);
        if (existing != null && compareVersions(existing.versionName, latest.versionName) == 0) {
            phase = Phase.READY;
            phaseVersion = latest.versionName;
            phaseMessage = null;
            String notified = prefs(app).getString(KEY_NOTIFIED, null);
            String postponed = postponedVersion(app);
            if (notifyOnReady && !latest.versionName.equals(notified) && !latest.versionName.equals(postponed)) {
                notifyReady(app, latest);
            }
            return CheckResult.ready(latest);
        }

        if (!isAutoUpdateEnabled(app)) {
            phase = Phase.AVAILABLE;
            phaseVersion = latest.versionName;
            phaseMessage = null;
            return CheckResult.available(latest);
        }

        phase = Phase.DOWNLOADING;
        phaseVersion = latest.versionName;
        phaseMessage = null;
        try {
            return downloadInternal(app, latest, notifyOnReady);
        } catch (Throwable throwable) {
            Log.w(TAG, "Update download failed", throwable);
            String message = friendlyError(throwable);
            partFile(app).delete();
            updateFile(app).delete();
            prefs(app).edit().remove(KEY_DOWNLOADED).remove(KEY_NOTIFIED).commit();
            phase = Phase.ERROR;
            phaseMessage = message;
            return CheckResult.error(message);
        }
    }

    private static CheckResult downloadInternal(Context app, Release release, boolean notifyOnReady) throws IOException {
        File file = updateFile(app);
        File part = partFile(app);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        part.delete();
        file.delete();
        prefs(app).edit().remove(KEY_DOWNLOADED).remove(KEY_NOTIFIED).commit();

        try {
            downloadTo(release.downloadUrl, part);
            if (part.length() <= 0L) {
                throw new IOException("Downloaded file is empty");
            }
            if (file.exists()) {
                file.delete();
            }
            if (!part.renameTo(file)) {
                copyFile(part, file);
                part.delete();
            }
            if (file.length() <= 0L) {
                throw new IOException("Downloaded file is empty");
            }
        } catch (Throwable throwable) {
            part.delete();
            file.delete();
            if (throwable instanceof IOException) {
                throw (IOException) throwable;
            }
            throw new IOException(throwable.getMessage(), throwable);
        }

        SharedPreferences.Editor editor = prefs(app).edit()
                .putString(KEY_DOWNLOADED, release.versionName)
                .remove(KEY_POSTPONED)
                .remove(KEY_NOTIFIED);
        String skipped = prefs(app).getString(KEY_SKIPPED, null);
        if (skipped != null && compareVersions(release.versionName, skipped) > 0) {
            editor.remove(KEY_SKIPPED);
        }
        editor.commit();

        phase = Phase.READY;
        phaseVersion = release.versionName;
        phaseMessage = null;
        if (notifyOnReady) {
            notifyReady(app, release);
        }
        return CheckResult.ready(release);
    }

    private static void copyFile(File source, File destination) throws IOException {
        try (InputStream input = new java.io.FileInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
        }
    }

    // ---------------------------------------------------------------------------------------------
    // GitHub release lookup
    // ---------------------------------------------------------------------------------------------

    private static Release fetchLatestRelease(String current) {
        try {
            return fetchViaApi(current);
        } catch (Throwable throwable) {
            Log.w(TAG, "GitHub API check failed, using releases feed: " + throwable.getMessage());
            try {
                return fetchViaAtom(current);
            } catch (Throwable atomError) {
                throw new RuntimeException(atomError.getMessage(), atomError);
            }
        }
    }

    private static Release fetchViaApi(String current) throws Exception {
        HttpURLConnection connection = openConnection(API_URL);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("GitHub API HTTP " + code);
            }
            String body = readStream(connection.getInputStream());
            JSONArray releases = new JSONArray(body);
            Release best = null;
            for (int i = 0; i < releases.length(); i++) {
                JSONObject release = releases.optJSONObject(i);
                if (release == null || release.optBoolean("draft", false) || release.optBoolean("prerelease", false)) {
                    continue;
                }
                String tag = release.optString("tag_name", "").trim();
                if (tag.isEmpty()) {
                    continue;
                }
                String version = normalizeVersion(tag);
                if (compareVersions(version, current) <= 0) {
                    continue;
                }
                JSONArray assets = release.optJSONArray("assets");
                if (assets == null) {
                    continue;
                }
                String releaseUrl = null;
                String debugUrl = null;
                for (int j = 0; j < assets.length(); j++) {
                    JSONObject asset = assets.optJSONObject(j);
                    if (asset == null) {
                        continue;
                    }
                    String name = asset.optString("name", "");
                    String url = asset.optString("browser_download_url", "");
                    if ("app-release.apk".equals(name) && !url.isEmpty()) {
                        releaseUrl = url;
                    }
                    if ("app-debug.apk".equals(name) && !url.isEmpty()) {
                        debugUrl = url;
                    }
                }
                String assetName;
                String downloadUrl;
                if (releaseUrl != null) {
                    assetName = "app-release.apk";
                    downloadUrl = releaseUrl;
                } else if (debugUrl != null) {
                    assetName = "app-debug.apk";
                    downloadUrl = debugUrl;
                } else {
                    continue;
                }
                String pageUrl = release.optString("html_url", RELEASES_URL + "/tag/" + tag);
                Release candidate = new Release(version, tag, assetName, downloadUrl, pageUrl);
                if (best == null || compareVersions(candidate.versionName, best.versionName) > 0) {
                    best = candidate;
                }
            }
            return best;
        } finally {
            connection.disconnect();
        }
    }

    private static Release fetchViaAtom(String current) throws Exception {
        Map<String, String> candidates = new LinkedHashMap<>();
        HttpURLConnection connection = openConnection(ATOM_URL);
        connection.setRequestProperty("Accept", "application/atom+xml, application/xml, text/xml");
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code > 299) {
                throw new IOException("GitHub releases feed HTTP " + code);
            }
            XmlPullParser parser = Xml.newPullParser();
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            parser.setInput(connection.getInputStream(), null);
            int event = parser.getEventType();
            boolean inEntry = false;
            String title = "";
            String link = "";
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    String name = parser.getName();
                    if ("entry".equals(name)) {
                        inEntry = true;
                        title = "";
                        link = "";
                    } else if (inEntry && "title".equals(name)) {
                        title = parser.nextText().trim();
                    } else if (inEntry && "link".equals(name)) {
                        String rel = parser.getAttributeValue(null, "rel");
                        String href = parser.getAttributeValue(null, "href");
                        if (href != null && !href.isEmpty()
                                && ("alternate".equals(rel) || href.contains("/releases/tag/"))) {
                            link = href;
                        }
                    }
                } else if (event == XmlPullParser.END_TAG && "entry".equals(parser.getName())) {
                    inEntry = false;
                    String tag = tagFromEntry(title, link);
                    if (tag != null) {
                        String version = normalizeVersion(tag);
                        if (compareVersions(version, current) > 0) {
                            candidates.put(version, tag);
                        }
                    }
                }
                event = parser.next();
            }
        } finally {
            connection.disconnect();
        }

        List<String> versions = new ArrayList<>(candidates.keySet());
        Collections.sort(versions, new Comparator<String>() {
            @Override
            public int compare(String left, String right) {
                return compareVersions(right, left);
            }
        });
        for (String version : versions) {
            String tag = candidates.get(version);
            String pageUrl = RELEASES_URL + "/tag/" + tag;
            String releaseUrl = DOWNLOAD_BASE + "/" + tag + "/app-release.apk";
            if (assetExists(releaseUrl)) {
                return new Release(version, tag, "app-release.apk", releaseUrl, pageUrl);
            }
            String debugUrl = DOWNLOAD_BASE + "/" + tag + "/app-debug.apk";
            if (assetExists(debugUrl)) {
                return new Release(version, tag, "app-debug.apk", debugUrl, pageUrl);
            }
        }
        return null;
    }

    private static String tagFromEntry(String title, String link) {
        String fromLink = substringAfter(link, "/releases/tag/").trim();
        if (!fromLink.isEmpty()) {
            try {
                return URLDecoder.decode(fromLink, "UTF-8");
            } catch (Exception ignored) {
                return fromLink;
            }
        }
        return title.isEmpty() ? null : title;
    }

    private static String substringAfter(String value, String separator) {
        int index = value.indexOf(separator);
        return index < 0 ? "" : value.substring(index + separator.length());
    }

    private static boolean assetExists(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("HEAD");
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(15_000);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            int code = connection.getResponseCode();
            return code >= 200 && code <= 399;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String normalizeVersion(String tag) {
        String trimmed = tag.trim();
        if (trimmed.startsWith("v") || trimmed.startsWith("V")) {
            return trimmed.substring(1);
        }
        return trimmed;
    }

    public static int compareVersions(String leftVersion, String rightVersion) {
        int[] left = versionParts(leftVersion);
        int[] right = versionParts(rightVersion);
        int count = Math.max(left.length, right.length);
        for (int i = 0; i < count; i++) {
            int x = i < left.length ? left[i] : 0;
            int y = i < right.length ? right[i] : 0;
            if (x != y) {
                return x < y ? -1 : 1;
            }
        }
        return 0;
    }

    private static int[] versionParts(String version) {
        String core = version.trim();
        if (core.startsWith("v") || core.startsWith("V")) {
            core = core.substring(1);
        }
        int dash = core.indexOf('-');
        if (dash >= 0) {
            core = core.substring(0, dash);
        }
        int plus = core.indexOf('+');
        if (plus >= 0) {
            core = core.substring(0, plus);
        }
        String[] pieces = core.split("\\.");
        int[] parts = new int[pieces.length];
        for (int i = 0; i < pieces.length; i++) {
            try {
                parts[i] = Integer.parseInt(pieces[i]);
            } catch (NumberFormatException ignored) {
                parts[i] = 0;
            }
        }
        return parts;
    }

    // ---------------------------------------------------------------------------------------------
    // Network helpers
    // ---------------------------------------------------------------------------------------------

    private static HttpURLConnection openConnection(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(20_000);
        connection.setReadTimeout(30_000);
        connection.setRequestProperty("User-Agent", USER_AGENT);
        return connection;
    }

    private static String readStream(InputStream input) throws IOException {
        try (InputStream stream = input) {
            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = stream.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return output.toString("UTF-8");
        }
    }

    private static void downloadTo(String url, File destination) throws IOException {
        HttpURLConnection connection = openConnection(url);
        connection.setRequestMethod("GET");
        connection.setReadTimeout(60_000);
        connection.setRequestProperty("Accept", "application/octet-stream");
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code > 299) {
                throw new IOException("Download failed (HTTP " + code + ")");
            }
            int expected = connection.getContentLength();
            long total = 0L;
            try (InputStream input = connection.getInputStream();
                 FileOutputStream output = new FileOutputStream(destination)) {
                byte[] buffer = new byte[16 * 1024];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                    total += read;
                }
                output.flush();
            }
            if (expected > 0 && total != expected) {
                throw new IOException("Incomplete download");
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String friendlyError(Throwable throwable) {
        String raw = throwable.getMessage() == null ? "" : throwable.getMessage().trim();
        String lower = raw.toLowerCase();
        if (lower.contains("http 403") || lower.contains("rate limit")) {
            return "GitHub is busy right now. Try again later.";
        }
        if (lower.contains("unknownhost") || lower.contains("unable to resolve host")
                || lower.contains("failed to connect") || lower.contains("timed out")
                || lower.contains("timeout")) {
            return "Check your internet connection and try again.";
        }
        if (lower.contains("incomplete download") || lower.contains("empty")) {
            return "The download didn't finish. Try again.";
        }
        return "Something went wrong. Try again.";
    }

    // ---------------------------------------------------------------------------------------------
    // Notifications and downloaded-update lifecycle
    // ---------------------------------------------------------------------------------------------

    public static void postponeUpdate(Context context, String version) {
        Context app = context.getApplicationContext();
        prefs(app).edit().putString(KEY_POSTPONED, version).commit();
        cancelNotification(app);
    }

    public static void skipVersion(Context context, String version) {
        Context app = context.getApplicationContext();
        discardDownloaded(app);
        prefs(app).edit()
                .putString(KEY_SKIPPED, version)
                .remove(KEY_POSTPONED)
                .commit();
        cancelNotification(app);
        phase = Phase.IDLE;
        phaseVersion = null;
        phaseMessage = null;
    }

    private static void discardDownloaded(Context app) {
        Context application = app.getApplicationContext();
        updateFile(application).delete();
        partFile(application).delete();
        prefs(application).edit()
                .remove(KEY_DOWNLOADED)
                .remove(KEY_NOTIFIED)
                .commit();
    }

    public static Intent installIntent(Context context) {
        Context app = context.getApplicationContext();
        Uri uri = Uri.parse("content://" + app.getPackageName() + ".updates/update.apk");
        return new Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    public static void cancelNotification(Context context) {
        try {
            NotificationManager manager = (NotificationManager) context.getApplicationContext()
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void notifyReady(Context context, Release release) {
        Context app = context.getApplicationContext();
        NotificationManager manager = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }
        if (!NotificationManagerCompat.from(app).areNotificationsEnabled()) {
            Log.i(TAG, "Update notification skipped because notifications are disabled");
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "App updates",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Tells you when a Hysab Kytab update has been downloaded.");
            manager.createNotificationChannel(channel);
        }

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        Intent openIntent = new Intent(app, SplashActivity.class)
                .setAction(ACTION_OPEN_UPDATE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_VERSION, release.versionName);
        PendingIntent openPending = PendingIntent.getActivity(app, 100, openIntent, flags);

        Intent installIntent = new Intent(app, SplashActivity.class)
                .setAction(ACTION_INSTALL_UPDATE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_VERSION, release.versionName);
        PendingIntent installPending = PendingIntent.getActivity(app, 101, installIntent, flags);

        Intent laterIntent = new Intent(app, UpdateActionReceiver.class)
                .setAction(ACTION_UPDATE_LATER)
                .putExtra(EXTRA_VERSION, release.versionName);
        PendingIntent laterPending = PendingIntent.getBroadcast(app, 102, laterIntent, flags);

        Intent skipIntent = new Intent(app, UpdateActionReceiver.class)
                .setAction(ACTION_UPDATE_SKIP)
                .putExtra(EXTRA_VERSION, release.versionName);
        PendingIntent skipPending = PendingIntent.getBroadcast(app, 103, skipIntent, flags);

        String text = "Hysab Kytab v" + release.versionName + " is ready to install.";
        NotificationCompat.Builder builder = new NotificationCompat.Builder(app, CHANNEL_ID)
                .setSmallIcon(R.drawable.hk_icon)
                .setContentTitle("Hysab Kytab update ready")
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(openPending)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .addAction(R.drawable.hk_icon, "Install", installPending)
                .addAction(R.drawable.hk_icon, "Later", laterPending)
                .addAction(R.drawable.hk_icon, "Skip this version", skipPending);
        try {
            manager.notify(NOTIFICATION_ID, builder.build());
        } catch (Throwable throwable) {
            Log.w(TAG, "Unable to show update notification", throwable);
        }
        prefs(app).edit().putString(KEY_NOTIFIED, release.versionName).commit();
    }
}
