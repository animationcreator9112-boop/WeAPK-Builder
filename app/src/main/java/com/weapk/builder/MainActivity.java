
package com.weapk.builder;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.widget.*;
import android.view.View;
import android.graphics.Color;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

public class MainActivity extends Activity {

    EditText appName, packageName;
    TextView fileStatus;
    WebView preview;
    String htmlCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(245,247,250));

        TextView title = new TextView(this);
        title.setText("WeAPK Builder");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(35,70,150));
        title.setPadding(0,20,0,20);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("HTML to Android APK Converter");
        subtitle.setTextSize(14);
        root.addView(subtitle);

        Button importButton = new Button(this);
        importButton.setText("IMPORT HTML FILE");
        root.addView(importButton);

        fileStatus = new TextView(this);
        fileStatus.setText("No HTML file selected");
        fileStatus.setPadding(0,15,0,15);
        root.addView(fileStatus);

        appName = new EditText(this);
        appName.setHint("Application Name");
        appName.setSingleLine(true);
        root.addView(appName);

        packageName = new EditText(this);
        packageName.setHint("Package Name");
        packageName.setText("com.example.myapp");
        packageName.setSingleLine(true);
        root.addView(packageName);

        TextView previewTitle = new TextView(this);
        previewTitle.setText("HTML Preview");
        previewTitle.setTextSize(19);
        previewTitle.setPadding(0,20,0,10);
        root.addView(previewTitle);

        preview = new WebView(this);
        preview.setBackgroundColor(Color.WHITE);

        WebSettings settings = preview.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        root.addView(preview,
            new LinearLayout.LayoutParams(
                -1, 350
            )
        );

        Button buildButton = new Button(this);
        buildButton.setText("BUILD APK");
        root.addView(buildButton);

        TextView footer = new TextView(this);
        footer.setText("WeAPK Builder | Version 1.0");
        footer.setPadding(0,20,0,10);
        root.addView(footer);

        setContentView(root);

        importButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("text/html");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, 100);
        });

        buildButton.setOnClickListener(v -> {
            if (htmlCode.isEmpty()) {
                Toast.makeText(this,
                    "Please import an HTML file first!",
                    Toast.LENGTH_LONG).show();
                return;
            }

            if (appName.getText().toString().trim().isEmpty()) {
                appName.setError("Enter application name");
                return;
            }

            if (!packageName.getText().toString()
                .matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+")) {
                packageName.setError("Invalid package name");
                return;
            }

            Toast.makeText(this,
                "HTML ready. Online build server is the next step.",
                Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 &&
            resultCode == Activity.RESULT_OK &&
            data != null) {

            Uri uri = data.getData();

            try {
                InputStream input =
                    getContentResolver().openInputStream(uri);

                ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

                byte[] buffer = new byte[4096];
                int length;

                while ((length = input.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }

                input.close();

                htmlCode = output.toString("UTF-8");

                fileStatus.setText("HTML file imported successfully!");

                preview.loadDataWithBaseURL(
                    null,
                    htmlCode,
                    "text/html",
                    "UTF-8",
                    null
                );

            } catch (Exception e) {
                Toast.makeText(this,
                    "Unable to read HTML file",
                    Toast.LENGTH_LONG).show();
            }
        }
    }
}
