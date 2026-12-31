package app.garnet.muse.echobtn;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Self-update via GitHub Releases (Garnet0115/echo-navi). */
public class Updater {
    private static final String API =
            "https://api.github.com/repos/Garnet0115/echo-navi/releases/latest";

    public static void check(final Activity activity, final boolean manual) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String json = fetch(API);
                    JSONObject rel = new JSONObject(json);
                    String tag = rel.optString("tag_name", "");
                    String latest = tag.startsWith("v") ? tag.substring(1) : tag;
                    String current = currentVersion(activity);
                    if (!isNewer(latest, current)) {
                        if (manual) toast(activity,
                                "最新版です (v" + current + ")");
                        return;
                    }
                    String apkUrl = null;
                    JSONArray assets = rel.optJSONArray("assets");
                    if (assets != null) {
                        for (int i = 0; i < assets.length(); i++) {
                            JSONObject a = assets.getJSONObject(i);
                            if (a.optString("name", "").endsWith(".apk")) {
                                apkUrl = a.optString("browser_download_url");
                                break;
                            }
                        }
                    }
                    if (apkUrl == null) {
                        if (manual) toast(activity, "APKが見つかりません");
                        return;
                    }
                    toast(activity, "v" + latest + " をダウンロード中…");
                    File apk = download(activity, apkUrl);
                    install(activity, apk);
                } catch (Exception e) {
                    if (manual) toast(activity, "更新確認に失敗しました");
                }
            }
        }).start();
    }

    private static String currentVersion(Activity a) {
        try {
            PackageInfo pi = a.getPackageManager().getPackageInfo(a.getPackageName(), 0);
            return pi.versionName;
        } catch (Exception e) {
            return "0";
        }
    }

    static boolean isNewer(String latest, String current) {
        String[] l = latest.split("\\."), c = current.split("\\.");
        for (int i = 0; i < Math.max(l.length, c.length); i++) {
            int lv = i < l.length ? parse(l[i]) : 0;
            int cv = i < c.length ? parse(c[i]) : 0;
            if (lv != cv) return lv > cv;
        }
        return false;
    }

    private static int parse(String s) {
        try { return Integer.parseInt(s.replaceAll("[^0-9]", "")); }
        catch (Exception e) { return 0; }
    }

    private static String fetch(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        conn.setRequestProperty("User-Agent", "EchoNavi");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        BufferedReader r = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close();
        return sb.toString();
    }

    private static File download(Activity a, String url) throws Exception {
        File dir = new File(a.getExternalFilesDir(null), "update");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "echo-navi-update.apk");
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestProperty("User-Agent", "EchoNavi");
        conn.setInstanceFollowRedirects(true);
        InputStream in = conn.getInputStream();
        FileOutputStream fos = new FileOutputStream(out);
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
        fos.close();
        in.close();
        return out;
    }

    private static void install(final Activity a, File apk) {
        if (Build.VERSION.SDK_INT >= 26
                && !a.getPackageManager().canRequestPackageInstalls()) {
            toast(a, "「不明なアプリのインストール」を許可してください");
            Intent s = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + a.getPackageName()));
            a.startActivity(s);
            return;
        }
        Uri uri = Uri.parse("content://" + a.getPackageName() + ".files/update.apk");
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        a.startActivity(i);
    }

    private static void toast(final Activity a, final String msg) {
        a.runOnUiThread(new Runnable() {
            @Override public void run() {
                Toast.makeText(a, msg, Toast.LENGTH_LONG).show();
            }
        });
    }
}
