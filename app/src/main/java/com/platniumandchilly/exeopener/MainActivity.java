package com.platniumandchilly.exeopener;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int PICK_EXE = 41;
    private static final String PREFS = "platnium_opener";
    private static final String FILES = "exe_uris";
    private final ArrayList<String> exeUris = new ArrayList<>();
    private LinearLayout content;
    private TextView status;
    private String selectedUri = null;
    private int page = 0;

    private final int bg = Color.rgb(13, 17, 27);
    private final int panel = Color.rgb(24, 31, 46);
    private final int accent = Color.rgb(68, 166, 255);
    private final int muted = Color.rgb(164, 178, 199);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        loadFiles();
        buildShell();
        showLibrary();
    }

    private void buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(26, 18, 26, 18);
        root.setBackgroundColor(bg);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("PLATNIUM OPENER", 25, Color.WHITE, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView version = text("ANDROID VR  •  v1.0", 12, muted, true);
        header.addView(version);
        root.addView(header);

        LinearLayout nav = new LinearLayout(this);
        nav.setPadding(0, 16, 0, 14);
        Button library = button("LIBRARY");
        Button controls = button("CONTROLS");
        Button settings = button("SETTINGS");
        nav.addView(library, weighted());
        nav.addView(controls, weighted());
        nav.addView(settings, weighted());
        library.setOnClickListener(v -> { page = 0; showLibrary(); });
        controls.setOnClickListener(v -> { page = 1; showControls(); });
        settings.setOnClickListener(v -> { page = 2; showSettings(); });
        root.addView(nav);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 2, 0, 8);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        status = text("Ready • Add a Windows EXE to get started", 13, muted, false);
        status.setPadding(4, 12, 4, 0);
        root.addView(status);
        setContentView(root);
    }

    private LinearLayout.LayoutParams weighted() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 48, 1);
        p.setMargins(0, 0, 8, 0);
        return p;
    }

    private void showLibrary() {
        content.removeAllViews();
        addHeading("YOUR LIBRARY", "Import Windows programs and keep them in one place.");
        Button add = button("+  ADD EXE FILE");
        add.setOnClickListener(v -> pickExe());
        content.addView(add, full(54));
        space(14);
        if (exeUris.isEmpty()) {
            addCard("No EXE files yet", "Choose ADD EXE FILE to browse for a .exe file. Android will ask you to grant access to it.");
        } else {
            for (String raw : new ArrayList<>(exeUris)) {
                Uri uri = Uri.parse(raw);
                String name = displayName(uri);
                LinearLayout card = card();
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout details = new LinearLayout(this);
                details.setOrientation(LinearLayout.VERTICAL);
                details.addView(text(name, 17, Color.WHITE, true));
                details.addView(text("Windows executable • Imported file", 12, muted, false));
                row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
                Button launch = smallButton("OPEN");
                launch.setOnClickListener(v -> launchExe(raw, name));
                row.addView(launch);
                Button remove = smallButton("✕");
                remove.setOnClickListener(v -> removeFile(raw));
                row.addView(remove);
                card.addView(row);
                content.addView(card);
                space(9);
            }
        }
        addCard("Compatibility note", "An .exe file is not an Android app. Platnium Opener needs a compatible Windows runtime installed and integrated before it can run Windows programs.");
    }

    private void showControls() {
        content.removeAllViews();
        addHeading("GAME CONTROLS", "A 2D touch-control layout for compatible Windows games.");
        addCard("LEFT STICK", "Movement • Walk • Drive • Strafe");
        JoystickView left = new JoystickView("MOVE");
        content.addView(left, new LinearLayout.LayoutParams(-1, 205));
        addCard("RIGHT STICK", "Camera • Aim • Look around");
        JoystickView right = new JoystickView("LOOK");
        content.addView(right, new LinearLayout.LayoutParams(-1, 205));

        TextView actionTitle = text("ACTION BUTTONS", 15, Color.WHITE, true);
        actionTitle.setPadding(2, 14, 2, 8);
        content.addView(actionTitle);
        LinearLayout buttons = new LinearLayout(this);
        String[] labels = {"A", "B", "X", "Y", "L1", "R1", "L2", "R2"};
        for (String label : labels) {
            Button b = smallButton(label);
            b.setOnTouchListener((v, e) -> {
                if (e.getAction() == MotionEvent.ACTION_DOWN) status.setText("Button " + label + " pressed • Waiting for runtime connection");
                if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) status.setText("Button " + label + " released");
                return true;
            });
            buttons.addView(b, new LinearLayout.LayoutParams(0, 54, 1));
        }
        content.addView(buttons);
        addCard("Input integration", "Touch controls are displayed in this launcher prototype. To control a running EXE, the Windows runtime must accept Platnium Opener's input events. This connection is not yet included.");
    }

    private void showSettings() {
        content.removeAllViews();
        addHeading("SETTINGS", "Configure the launcher.");
        addCard("Application", "Platnium Opener\nPackage: com.platniumandchilly.exeopener\nVersion: 1.0.0");
        addCard("Target device", "Designed for landscape use on Android-based VR headsets, including Meta Quest where sideloading and permissions allow.");
        addCard("Runtime status", "Not connected. A compatible Wine/Windows compatibility runtime and a supported integration interface are required for EXE execution.");
        Button clear = button("CLEAR IMPORTED FILES");
        clear.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Clear library?")
                .setMessage("This removes saved entries from Platnium Opener. It does not delete the original files.")
                .setNegativeButton("CANCEL", null).setPositiveButton("CLEAR", (d, w) -> {
                    exeUris.clear(); saveFiles(); showSettings();
                }).show());
        content.addView(clear, full(50));
    }

    private void addHeading(String title, String subtitle) {
        content.addView(text(title, 19, Color.WHITE, true));
        TextView sub = text(subtitle, 13, muted, false);
        sub.setPadding(0, 5, 0, 16);
        content.addView(sub);
    }

    private void addCard(String title, String body) {
        LinearLayout c = card();
        c.addView(text(title, 15, Color.WHITE, true));
        TextView b = text(body, 13, muted, false);
        b.setPadding(0, 7, 0, 0);
        c.addView(b);
        content.addView(c);
        space(10);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(16, 14, 16, 14);
        c.setBackground(round(panel, 16));
        return c;
    }

    private void space(int h) {
        View s = new View(this);
        content.addView(s, new LinearLayout.LayoutParams(1, h));
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setBackground(round(accent, 12));
        return b;
    }

    private Button smallButton(String label) {
        Button b = button(label);
        b.setTextSize(11);
        b.setPadding(7, 0, 7, 0);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, 44);
        p.setMargins(5, 0, 0, 0);
        b.setLayoutParams(p);
        return b;
    }

    private LinearLayout.LayoutParams full(int height) {
        return new LinearLayout.LayoutParams(-1, height);
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private void pickExe() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, PICK_EXE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_EXE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String name = displayName(uri);
            if (!name.toLowerCase().endsWith(".exe")) {
                new AlertDialog.Builder(this).setTitle("Not an EXE file")
                        .setMessage("Please select a Windows .exe file.")
                        .setPositiveButton("OK", null).show();
                return;
            }
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
            String value = uri.toString();
            if (!exeUris.contains(value)) exeUris.add(value);
            selectedUri = value;
            saveFiles();
            status.setText("Imported " + name);
            showLibrary();
        }
    }

    private String displayName(Uri uri) {
        String last = uri.getLastPathSegment();
        if (last == null || last.isEmpty()) return "Windows application.exe";
        int slash = last.lastIndexOf('/');
        if (slash >= 0) last = last.substring(slash + 1);
        try { return java.net.URLDecoder.decode(last, "UTF-8"); }
        catch (Exception e) { return last; }
    }

    private void launchExe(String raw, String name) {
        Uri uri = Uri.parse(raw);
        Intent run = new Intent("com.platniumandchilly.exeopener.action.RUN_EXE");
        run.setData(uri);
        run.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        run.putExtra("exe_uri", raw);
        run.putExtra("display_name", name);
        if (run.resolveActivity(getPackageManager()) != null) {
            try {
                startActivity(run);
                status.setText("Sent " + name + " to the configured Windows runtime");
            } catch (Exception e) {
                showRuntimeHelp(name);
            }
        } else {
            showRuntimeHelp(name);
        }
    }

    private void showRuntimeHelp(String name) {
        new AlertDialog.Builder(this).setTitle("Windows runtime not connected")
                .setMessage("Platnium Opener imported " + name + ", but no compatible runtime integration was found. Android cannot execute Windows EXE files by itself. A compatible Windows runtime and a bridge that supports the Platnium Opener RUN_EXE intent are required.")
                .setPositiveButton("OK", null).show();
        status.setText("Runtime not connected • EXE was not started");
    }

    private void removeFile(String raw) {
        exeUris.remove(raw);
        saveFiles();
        showLibrary();
    }

    private void loadFiles() {
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> saved = p.getStringSet(FILES, new HashSet<>());
        exeUris.clear();
        exeUris.addAll(saved);
    }

    private void saveFiles() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putStringSet(FILES, new HashSet<>(exeUris)).apply();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getDevice() != null && event.getDevice().isGamepad()) {
            status.setText("Controller input detected • Key " + keyCode + " • Runtime bridge pending");
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override public boolean onGenericMotionEvent(MotionEvent event) {
        if ((event.getSource() & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                && event.getAction() == MotionEvent.ACTION_MOVE) {
            float x = event.getAxisValue(MotionEvent.AXIS_X);
            float y = event.getAxisValue(MotionEvent.AXIS_Y);
            status.setText(String.format("Gamepad stick detected • X %.2f  Y %.2f • Runtime bridge pending", x, y));
            return true;
        }
        return super.onGenericMotionEvent(event);
    }

    private class JoystickView extends View {
        private final String label;
        private float x, y;
        private final android.graphics.Paint paint = new android.graphics.Paint(3);
        JoystickView(String label) {
            super(MainActivity.this);
            this.label = label;
            setFocusable(true);
        }
        @Override protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float radius = Math.min(getWidth() * .18f, getHeight() * .39f);
            paint.setColor(Color.rgb(34, 46, 66)); c.drawCircle(cx, cy, radius, paint);
            paint.setColor(accent); paint.setStyle(android.graphics.Paint.Style.STROKE); paint.setStrokeWidth(4);
            c.drawCircle(cx, cy, radius, paint); paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(Color.rgb(110, 190, 255)); c.drawCircle(cx + x * radius * .58f, cy + y * radius * .58f, radius * .34f, paint);
            paint.setColor(Color.WHITE); paint.setTextSize(23); paint.setTextAlign(android.graphics.Paint.Align.CENTER);
            c.drawText(label, cx, cy + radius + 30, paint);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float radius = Math.min(getWidth() * .18f, getHeight() * .39f);
            if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                x = 0; y = 0; status.setText(label + " stick released • Runtime bridge pending");
            } else {
                x = Math.max(-1f, Math.min(1f, (e.getX() - cx) / radius));
                y = Math.max(-1f, Math.min(1f, (e.getY() - cy) / radius));
                status.setText(String.format("%s stick • X %.2f  Y %.2f • Runtime bridge pending", label, x, y));
            }
            invalidate();
            return true;
        }
    }
}
