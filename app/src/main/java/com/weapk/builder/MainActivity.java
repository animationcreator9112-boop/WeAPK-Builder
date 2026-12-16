
package com.weapk.builder;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.widget.*;
import android.graphics.Color;
import android.view.View;
import android.view.Gravity;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    EditText appName, packageName;
    TextView fileStatus, buildStatus;
    WebView preview;

    String htmlCode = "";

    // Gantikan dengan URL Cloudflare Worker kau nanti.
    private static final String WORKER_URL =
        "https://weapk-builder.animationcreator9112.workers.dev/";

    private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(245, 247, 250));

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("WeAPK Builder");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(35, 70, 150));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 25, 0, 10);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("HTML to Android APK Converter");
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(Color.GRAY);
        content.addView(subtitle);

        addSpace(content, 20);

        TextView importLabel = new TextView(this);
        importLabel.setText("1. IMPORT HTML");
        importLabel.setTextSize(17);
        importLabel.setTextColor(Color.BLACK);
        content.addView(importLabel);

        Button importButton = new Button(this);
        importButton.setText("SELECT HTML FILE");
        content.addView(importButton);

        fileStatus = new TextView(this);
        fileStatus.setText("No HTML file selected");
        fileStatus.setTextColor(Color.DKGRAY);
        fileStatus.setPadding(0, 12, 0, 12);
        content.addView(fileStatus);

        addSpace(content, 10);

        TextView settingsTitle = new TextView(this);
        settingsTitle.setText("2. APPLICATION SETTINGS");
        settingsTitle.setTextSize(17);
        settingsTitle.setTextColor(Color.BLACK);
        content.addView(settingsTitle);

        appName = new EditText(this);
        appName.setHint("Application Name");
        appName.setSingleLine(true);
        content.addView(appName);

        packageName = new EditText(this);
        packageName.setHint("Package ID");
        packageName.setSingleLine(true);
        packageName.setText("com.example.myapp");
        content.addView(packageName);

        addSpace(content, 15);

        TextView previewTitle = new TextView(this);
        previewTitle.setText("3. HTML PREVIEW");
        previewTitle.setTextSize(17);
        previewTitle.setTextColor(Color.BLACK);
        content.addView(previewTitle);

        preview = new WebView(this);
        preview.setBackgroundColor(Color.WHITE);

        WebSettings settings = preview.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        content.addView(preview,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                400
            )
        );

        addSpace(content, 20);

        TextView buildTitle = new TextView(this);
        buildTitle.setText("4. BUILD APPLICATION");
        buildTitle.setTextSize(17);
        buildTitle.setTextColor(Color.BLACK);
        content.addView(buildTitle);

        Button buildButton = new Button(this);
        buildButton.setText("BUILD APK");
        content.addView(buildButton);

        buildStatus = new TextView(this);
        buildStatus.setText("Ready to build");
        buildStatus.setTextColor(Color.DKGRAY);
        buildStatus.setPadding(0, 15, 0, 15);
        content.addView(buildStatus);

        TextView footer = new TextView(this);
        footer.setText("WeAPK Builder | Version 1.0");
        footer.setGravity(Gravity.CENTER);
        footer.setTextColor(Color.GRAY);
        footer.setPadding(0, 25, 0, 15);
        content.addView(footer);

        scroll.addView(content);
        root.addView(scroll);

        setContentView(root);

        importButton.setOnClickListener(v -> selectHTML());

        buildButton.setOnClickListener(v -> buildAPK());
    }

    private void addSpace(LinearLayout layout, int height) {
        View space = new View(this);
        layout.addView(space,
            new LinearLayout.LayoutParams(
                1, height
            )
        );
    }

    private void selectHTML() {
        Intent intent = new Intent(
            Intent.ACTION_OPEN_DOCUMENT
        );

        intent.setType("text/html");
        intent.addCategory(
            Intent.CATEGORY_OPENABLE
        );

        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(
            requestCode, resultCode, data
        );

        if (requestCode == 100 &&
            resultCode == Activity.RESULT_OK &&
            data != null) {

            Uri uri = data.getData();

            try {
                InputStream input =
                    getContentResolver()
                    .openInputStream(uri);

                ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

                byte[] buffer = new byte[8192];
                int length;

                while ((length = input.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }

                input.close();

                htmlCode = output.toString("UTF-8");

                fileStatus.setText(
                    "HTML imported successfully!"
                );

                preview.loadDataWithBaseURL(
                    null,
                    htmlCode,
                    "text/html",
                    "UTF-8",
                    null
                );

            } catch (Exception e) {
                fileStatus.setText(
                    "Failed to import HTML"
                );
            }
        }
    }

    private void buildAPK() {

        String name = appName.getText()
            .toString().trim();

        String packageId = packageName.getText()
            .toString().trim();

        if (htmlCode.isEmpty()) {
            showMessage("Import an HTML file first!");
            return;
        }

        if (name.isEmpty()) {
            appName.setError("Enter app name");
            return;
        }

        if (!packageId.matches(
            "[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+"
        )) {
            packageName.setError("Invalid Package ID");
            return;
        }

        if (WORKER_URL.contains("YOUR-WORKER")) {
            showMessage(
                "Configure your Cloudflare Worker URL first."
            );
            return;
        }

        buildStatus.setText(
            "Uploading HTML to build server..."
        );

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL url = new URL(WORKER_URL);

                connection = (HttpURLConnection)
                    url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                );

                JSONObject json = new JSONObject();

                json.put("appName", name);
                json.put("packageName", packageId);
                json.put("html", htmlCode);

                byte[] body = json.toString()
                    .getBytes(StandardCharsets.UTF_8);

                connection.setFixedLengthStreamingMode(
                    body.length
                );

                try (OutputStream output =
                    connection.getOutputStream()) {

                    output.write(body);
                }

                int responseCode =
                    connection.getResponseCode();

                InputStream responseStream =
                    responseCode >= 200 &&
                    responseCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                StringBuilder response =
                    new StringBuilder();

                if (responseStream != null) {
                    BufferedReader reader =
                        new BufferedReader(
                            new InputStreamReader(
                                responseStream,
                                StandardCharsets.UTF_8
                            )
                        );

                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    reader.close();
                }

                final String result = response.toString();

                runOnUiThread(() -> {
                    if (responseCode >= 200 &&
                        responseCode < 300) {

                        buildStatus.setText(
                            "Build request submitted!\n" + result
                        );

                    } else {
                        buildStatus.setText(
                            "Server error: " +
                            responseCode + "\n" + result
                        );
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() ->
                    buildStatus.setText(
                        "Connection failed: " +
                        e.getMessage()
                    )
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {
        preview.destroy();
        executor.shutdown();
        super.onDestroy();
    }
}
