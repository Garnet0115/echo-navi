package app.garnet.muse.echobtn;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private SharedPreferences prefs;

    private TextView label(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTextSize(18);
        t.setPadding(0, 28, 0, 4);
        return t;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("btn", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(56, 40, 56, 40);
        root.setBackgroundColor(Color.rgb(24, 24, 32));

        TextView title = new TextView(this);
        title.setText("Navi設定 (Navi Setting)");
        title.setTextColor(Color.rgb(255, 183, 197));
        title.setTextSize(28);
        root.addView(title);

        TextView help = new TextView(this);
        help.setText("◁ 戻る　○ ホーム（長押しでNova/標準切替）　□ 下で選んだ動作\nバーをドラッグすると自由に移動できます");
        help.setTextColor(Color.LTGRAY);
        help.setTextSize(15);
        root.addView(help);

        // size
        final TextView sizeLabel = label("");
        root.addView(sizeLabel);
        SeekBar size = new SeekBar(this);
        size.setMax(100);
        size.setProgress(prefs.getInt("sizePct", 100) - 50);
        sizeLabel.setText("バーの大きさ: " + prefs.getInt("sizePct", 100) + "%");
        size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                sizeLabel.setText("バーの大きさ: " + (p + 50) + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                prefs.edit().putInt("sizePct", s.getProgress() + 50).apply();
            }
        });
        root.addView(size);

        // idle alpha
        final TextView alphaLabel = label("");
        root.addView(alphaLabel);
        SeekBar alpha = new SeekBar(this);
        alpha.setMax(90);
        alpha.setProgress(prefs.getInt("idleAlpha", 35) - 10);
        alphaLabel.setText("無操作時の薄さ: 不透明度 " + prefs.getInt("idleAlpha", 35) + "%");
        alpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                alphaLabel.setText("無操作時の薄さ: 不透明度 " + (p + 10) + "%");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                prefs.edit().putInt("idleAlpha", s.getProgress() + 10).apply();
            }
        });
        root.addView(alpha);

        // idle timeout
        final TextView idleLabel = label("");
        root.addView(idleLabel);
        SeekBar idle = new SeekBar(this);
        idle.setMax(55);
        idle.setProgress(prefs.getInt("idleSec", 8) - 5);
        idleLabel.setText("薄くなるまで: " + prefs.getInt("idleSec", 8) + "秒");
        idle.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                idleLabel.setText("薄くなるまで: " + (p + 5) + "秒");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                prefs.edit().putInt("idleSec", s.getProgress() + 5).apply();
            }
        });
        root.addView(idle);

        // square action
        root.addView(label("□ボタンの動作"));
        RadioGroup group = new RadioGroup(this);
        String[] names = {"アプリドロワー", "NewPipeを起動", "履歴（効かない機種あり）"};
        int current = prefs.getInt("squareAction", 0);
        for (int i = 0; i < names.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(names[i]);
            rb.setTextColor(Color.WHITE);
            rb.setTextSize(17);
            rb.setId(i + 100);
            if (i == current) rb.setChecked(true);
            group.addView(rb);
        }
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            public void onCheckedChanged(RadioGroup g, int id) {
                prefs.edit().putInt("squareAction", id - 100).apply();
            }
        });
        root.addView(group);

        Button apply = new Button(this);
        apply.setText("設定を反映してバーを表示");
        apply.setTextSize(19);
        apply.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!Settings.canDrawOverlays(MainActivity.this)) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName())));
                    return;
                }
                stopService(new Intent(MainActivity.this, BtnService.class));
                startService(new Intent(MainActivity.this, BtnService.class));
                finish();
            }
        });
        root.addView(apply);

        Button resetPos = new Button(this);
        resetPos.setText("バーの位置を下中央に戻す");
        resetPos.setTextSize(16);
        resetPos.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.edit().remove("barX").remove("barY").apply();
            }
        });
        root.addView(resetPos);

        Button update = new Button(this);
        update.setText("アップデートを確認 (Check for updates)");
        update.setTextSize(16);
        update.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Updater.check(MainActivity.this, true);
            }
        });
        root.addView(update);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }
}
