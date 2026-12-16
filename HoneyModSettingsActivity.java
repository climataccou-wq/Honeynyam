package org.telegram.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.InputType;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.HoneyMod;
import org.telegram.messenger.R;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SharedConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

/**
 * Вкладка «Настройки мода»: режим призрака, шрифт, цвет, иконка приложения и переключатели «Мёда».
 */
public class HoneyModSettingsActivity extends BaseFragment {

    private static final int REQUEST_FONT = 7771;

    private static final int TYPE_HEADER = 0, TYPE_CHECK = 1, TYPE_VALUE = 2, TYPE_INFO = 3, TYPE_SHADOW = 4;

    private RecyclerListView listView;
    private ListAdapter adapter;

    private int rowCount;
    private int contactTagRow;
    private int themePresetRow, themeCustomRow;
    private int proxyHeaderRow, proxyAddRow, proxyListRow, proxyInfoRow;
    private int ghostHeaderRow, ghostAllRow, ghostReadRow, ghostTypingRow, ghostOnlineRow, ghostStoriesRow, ghostInfoRow;
    private int lookHeaderRow, fontRow, colorRow, iconRow, lookInfoRow;
    private int colorsHeaderRow, roleRowStart, colorsResetRow, colorsInfoRow;
    private int honeyHeaderRow, keepDeletedRow, deletedModeRow, deletedLabelRow, keepOnceRow, onceModeRow, onceLabelRow, fakeGiftHideRow, funnyTypingRow, editHistoryRow, honeyInfoRow;

    // Цвета-пресеты для акцента
    private static final String[] COLOR_NAMES = {"Мёд", "Янтарь", "Малина", "Лайм", "Лагуна", "Индиго", "Сливка"};
    private static final int[] COLOR_VALUES = {
            0xFFF2A60C, 0xFFE8731A, 0xFFD6336C, 0xFF5CB85C, 0xFF1AA3A3, 0xFF5B6EE1, 0xFF9B59B6
    };

    // Системные шрифты (семейства Android)
    private static final String[] FONT_NAMES = {"По умолчанию", "Serif (с засечками)", "Monospace", "Узкий", "Casual", "Cursive", "Свой файл..."};
    private static final String[] FONT_FAMILIES = {null, "serif", "monospace", "sans-serif-condensed", "casual", "cursive", null};

    @Override
    public boolean onFragmentCreate() {
        updateRows();
        return super.onFragmentCreate();
    }

    private void updateRows() {
        rowCount = 0;
        proxyHeaderRow = rowCount++;
        proxyAddRow = rowCount++;
        proxyListRow = rowCount++;
        proxyInfoRow = rowCount++;
        ghostHeaderRow = rowCount++;
        ghostAllRow = rowCount++;
        ghostReadRow = rowCount++;
        ghostTypingRow = rowCount++;
        ghostOnlineRow = rowCount++;
        ghostStoriesRow = rowCount++;
        ghostInfoRow = rowCount++;

        lookHeaderRow = rowCount++;
        fontRow = rowCount++;
        colorRow = rowCount++;
        iconRow = rowCount++;
        lookInfoRow = rowCount++;

        colorsHeaderRow = rowCount++;
        themePresetRow = rowCount++;
        themeCustomRow = rowCount++;
        roleRowStart = rowCount;
        rowCount += HoneyMod.ROLE_IDS.length;
        colorsResetRow = rowCount++;
        colorsInfoRow = rowCount++;

        honeyHeaderRow = rowCount++;
        contactTagRow = rowCount++;
        keepDeletedRow = rowCount++;
        deletedModeRow = rowCount++;
        deletedLabelRow = rowCount++;
        keepOnceRow = rowCount++;
        onceModeRow = rowCount++;
        onceLabelRow = rowCount++;
        fakeGiftHideRow = rowCount++;
        funnyTypingRow = rowCount++;
        editHistoryRow = rowCount++;
        honeyInfoRow = rowCount++;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Настройки мода");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        adapter = new ListAdapter(context);

        FrameLayout frameLayout = new FrameLayout(context);
        fragmentView = frameLayout;
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, RecyclerView.VERTICAL, false));
        listView.setVerticalScrollBarEnabled(false);
        listView.setAdapter(adapter);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        listView.setOnItemClickListener((view, position) -> {
            if (position == contactTagRow) {
                showTagContacts();
            } else if (position == themePresetRow) {
                showThemePresets();
            } else if (position == themeCustomRow) {
                showCustomTheme();
            } else if (position == proxyAddRow) {
                showProxyLinkDialog();
            } else if (position == proxyListRow) {
                presentFragment(new ProxyListActivity());
            } else if (position == ghostAllRow) {
                boolean on = !(HoneyMod.ghostRead && HoneyMod.ghostTyping && HoneyMod.ghostOnline && HoneyMod.ghostStories);
                HoneyMod.setFlag("ghostRead", on);
                HoneyMod.setFlag("ghostTyping", on);
                HoneyMod.setFlag("ghostOnline", on);
                HoneyMod.setFlag("ghostStories", on);
                adapter.notifyDataSetChanged();
            } else if (position == ghostReadRow) {
                toggle(view, "ghostRead");
            } else if (position == ghostTypingRow) {
                toggle(view, "ghostTyping");
            } else if (position == ghostOnlineRow) {
                toggle(view, "ghostOnline");
            } else if (position == ghostStoriesRow) {
                toggle(view, "ghostStories");
            } else if (position == keepDeletedRow) {
                toggle(view, "keepDeleted");
            } else if (position == keepOnceRow) {
                toggle(view, "keepOnce");
                if (adapter != null) adapter.notifyDataSetChanged();
            } else if (position == onceModeRow) {
                showOnceModeDialog();
            } else if (position == onceLabelRow) {
                showOnceLabelDialog();
            } else if (position == fakeGiftHideRow) {
                toggle(view, "fakeGiftHideLabelForMe");
            } else if (position == deletedModeRow) {
                showDeletedModeDialog();
            } else if (position == deletedLabelRow) {
                showDeletedLabelDialog();
            } else if (position == funnyTypingRow) {
                toggle(view, "funnyTyping");
            } else if (position == editHistoryRow) {
                toggle(view, "editHistory");
            } else if (position >= roleRowStart && position < roleRowStart + HoneyMod.ROLE_IDS.length) {
                showRoleDialog(position - roleRowStart);
            } else if (position == colorsResetRow) {
                HoneyMod.resetRoleColors();
                colorChanged();
                toast("Цвета интерфейса сброшены");
            } else if (position == fontRow) {
                showFontDialog();
            } else if (position == colorRow) {
                showColorDialog();
            } else if (position == iconRow) {
                showIconDialog();
            }
        });
        return fragmentView;
    }

    private void toggle(View view, String flag) {
        boolean now = !HoneyMod.getFlag(flag);
        HoneyMod.setFlag(flag, now);
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(now);
        }
    }

    // ---------------------------------------------------------------- шрифт

    private void showFontDialog() {
        if (getParentActivity() == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Шрифт");
        b.setItems(FONT_NAMES, (dialog, which) -> {
            if (which == FONT_NAMES.length - 1) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try {
                    startActivityForResult(intent, REQUEST_FONT);
                } catch (Exception e) {
                    toast("Не удалось открыть выбор файла");
                }
            } else {
                HoneyMod.setSystemFont(FONT_FAMILIES[which]);
                fontChanged();
            }
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_FONT && resultCode == android.app.Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                if (HoneyMod.setFontFromUri(uri)) {
                    fontChanged();
                } else {
                    toast("Это не шрифт. Нужен файл .ttf или .otf");
                }
            }
        }
    }

    private void fontChanged() {
        if (adapter != null) adapter.notifyDataSetChanged();
        toast("Шрифт применится после перезапуска приложения");
    }

    // ---------------------------------------------------------------- цвет

    private void showColorDialog() {
        if (getParentActivity() == null) return;
        String[] items = new String[COLOR_NAMES.length + 2];
        System.arraycopy(COLOR_NAMES, 0, items, 0, COLOR_NAMES.length);
        items[COLOR_NAMES.length] = "Свой HEX...";
        items[COLOR_NAMES.length + 1] = "Сбросить цвет";
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Цвет акцента");
        b.setItems(items, (dialog, which) -> {
            if (which < COLOR_NAMES.length) {
                HoneyMod.setAccent(COLOR_VALUES[which]);
                colorChanged();
            } else if (which == COLOR_NAMES.length) {
                showHexDialog();
            } else {
                HoneyMod.setAccent(0);
                colorChanged();
            }
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void showHexDialog() {
        if (getParentActivity() == null) return;
        EditText edit = new EditText(getParentActivity());
        edit.setHint("#RRGGBB");
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        edit.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        int pad = AndroidUtilities.dp(24);
        edit.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));

        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Свой цвет");
        b.setView(edit);
        b.setPositiveButton("Применить", (dialog, which) -> {
            String t = edit.getText().toString().trim();
            if (!t.startsWith("#")) t = "#" + t;
            try {
                int c = Color.parseColor(t);
                HoneyMod.setAccent(c | 0xFF000000);
                colorChanged();
            } catch (IllegalArgumentException e) {
                toast("Не получилось разобрать цвет. Пример: #F2A60C");
            }
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void colorChanged() {
        if (adapter != null) adapter.notifyDataSetChanged();
        if (fragmentView != null) {
            fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        }
    }

    // ---------------------------------------------------------------- удалённые сообщения

    private void showDeletedModeDialog() {
        if (getParentActivity() == null) return;
        String[] names = new String[HoneyMod.DELETED_MODES.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = HoneyMod.DELETED_MODES[i] + (i == HoneyMod.deletedMode ? "  ✓" : "");
        }
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Как помечать удалённые");
        b.setItems(names, (dialog, which) -> {
            HoneyMod.setDeletedMode(which);
            if (adapter != null) adapter.notifyDataSetChanged();
            toast("Применится при следующей отрисовке: пролистни чат");
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void showOnceModeDialog() {
        if (getParentActivity() == null) return;
        String[] names = new String[HoneyMod.ONCE_MODES.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = HoneyMod.ONCE_MODES[i] + (i == HoneyMod.onceMode ? "  ✓" : "");
        }
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Как помечать одноразовые");
        b.setItems(names, (dialog, which) -> {
            HoneyMod.setOnceMode(which);
            if (adapter != null) adapter.notifyDataSetChanged();
            toast("Применится при следующей отрисовке: пролистни чат");
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void showOnceLabelDialog() {
        if (getParentActivity() == null) return;
        EditText edit = new EditText(getParentActivity());
        edit.setHint("одноразовое");
        edit.setSingleLine(true);
        edit.setText(HoneyMod.onceLabel);
        edit.setSelection(edit.getText().length());
        edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        edit.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        int pad = AndroidUtilities.dp(24);
        edit.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Текст метки");
        b.setView(edit);
        b.setPositiveButton("Применить", (dialog, which) -> {
            HoneyMod.setOnceLabel(edit.getText().toString());
            if (adapter != null) adapter.notifyDataSetChanged();
        });
        b.setNeutralButton("Сбросить", (dialog, which) -> {
            HoneyMod.setOnceLabel(null);
            if (adapter != null) adapter.notifyDataSetChanged();
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void showDeletedLabelDialog() {
        if (getParentActivity() == null) return;
        EditText edit = new EditText(getParentActivity());
        edit.setHint("удалено");
        edit.setSingleLine(true);
        edit.setText(HoneyMod.deletedLabel);
        edit.setSelection(edit.getText().length());
        edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        edit.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        int pad = AndroidUtilities.dp(24);
        edit.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Текст метки");
        b.setView(edit);
        b.setPositiveButton("Применить", (dialog, which) -> {
            HoneyMod.setDeletedLabel(edit.getText().toString());
            if (adapter != null) adapter.notifyDataSetChanged();
        });
        b.setNeutralButton("Сбросить", (dialog, which) -> {
            HoneyMod.setDeletedLabel(null);
            if (adapter != null) adapter.notifyDataSetChanged();
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    // ---------------------------------------------------------------- цвета интерфейса

    private static final int[] PALETTE = {
            0xFF000000, 0xFF1C1C1E, 0xFF2B2B30, 0xFFFFFFFF, 0xFFF2F2F7, 0xFFFFF4D6,
            0xFFF2A60C, 0xFFE8731A, 0xFFD9453B, 0xFFD6336C, 0xFF9B59B6, 0xFF5B6EE1,
            0xFF3390EC, 0xFF1AA3A3, 0xFF5CB85C, 0xFFA5D63F, 0xFF6B4423, 0xFF14213D
    };

    private void showRoleDialog(final int idx) {
        if (getParentActivity() == null) return;
        android.content.Context ctx = getParentActivity();

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        root.setPadding(pad, AndroidUtilities.dp(8), pad, 0);

        final EditText edit = new EditText(ctx);
        edit.setHint("#RRGGBB");
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        edit.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        int cur = HoneyMod.getRoleColor(idx);
        if (cur != 0) edit.setText(String.format("#%06X", cur & 0xFFFFFF));

        int perRow = 6;
        int size = AndroidUtilities.dp(40);
        int gap = AndroidUtilities.dp(4);
        LinearLayout row = null;
        for (int i = 0; i < PALETTE.length; i++) {
            if (i % perRow == 0) {
                row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_HORIZONTAL);
                root.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            final int color = PALETTE[i];
            View sw = new View(ctx);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(color);
            g.setStroke(AndroidUtilities.dp(1), 0x66808080);
            sw.setBackground(g);
            sw.setOnClickListener(v -> {
                edit.setText(String.format("#%06X", color & 0xFFFFFF));
                edit.setSelection(edit.getText().length());
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(gap, gap, gap, gap);
            row.addView(sw, lp);
        }
        root.addView(edit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle(HoneyMod.ROLE_TITLES[idx]);
        b.setView(root);
        b.setPositiveButton("Применить", (dialog, which) -> {
            String t = edit.getText().toString().trim();
            if (t.isEmpty()) {
                HoneyMod.setRoleColor(idx, 0);
                colorChanged();
                return;
            }
            if (!t.startsWith("#")) t = "#" + t;
            try {
                HoneyMod.setRoleColor(idx, Color.parseColor(t));
                colorChanged();
            } catch (IllegalArgumentException e) {
                toast("Не получилось разобрать цвет. Пример: #F2A60C");
            }
        });
        b.setNeutralButton("Сбросить", (dialog, which) -> {
            HoneyMod.setRoleColor(idx, 0);
            colorChanged();
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    // ---------------------------------------------------------------- иконка приложения

    private void showIconDialog() {
        if (getParentActivity() == null) return;
        LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
        String[] names = new String[icons.length];
        for (int i = 0; i < icons.length; i++) {
            names[i] = HoneyMod.iconTitle(icons[i]) + (LauncherIconController.isEnabled(icons[i]) ? "  ✓" : "");
        }
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle("Иконка приложения");
        b.setItems(names, (dialog, which) -> {
            LauncherIconController.setIcon(icons[which]);
            if (adapter != null) adapter.notifyDataSetChanged();
            toast("Иконка сменится через пару секунд. Лаунчер может её обновить не сразу");
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private String currentIconTitle() {
        for (LauncherIconController.LauncherIcon icon : LauncherIconController.LauncherIcon.values()) {
            if (LauncherIconController.isEnabled(icon)) {
                return HoneyMod.iconTitle(icon);
            }
        }
        return "";
    }

    private void toast(String s) {
        if (getParentActivity() != null) {
            Toast.makeText(getParentActivity(), s, Toast.LENGTH_LONG).show();
        }
    }

    // ---------------------------------------------------------------- прокси

    private void showProxyLinkDialog() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        EditText edit = new EditText(ctx);
        edit.setHint("tg://proxy?server=...&port=...&secret=...");
        edit.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        edit.setHintTextColor(Theme.getColor(Theme.key_dialogTextGray2));
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Ссылка на прокси");
        b.setView(edit);
        b.setPositiveButton("Подключить", (dialog, which) -> connectProxy(edit.getText().toString().trim()));
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void connectProxy(String link) {
        try {
            if (link.startsWith("t.me/")) link = "https://" + link;
            Uri uri = Uri.parse(link);
            String server = uri.getQueryParameter("server");
            int port = Integer.parseInt(uri.getQueryParameter("port"));
            if (server == null || server.isEmpty() || port < 1 || port > 65535) throw new IllegalArgumentException();
            String user = orEmpty(uri.getQueryParameter("user"));
            String pass = orEmpty(uri.getQueryParameter("pass"));
            String secret = orEmpty(uri.getQueryParameter("secret"));

            SharedConfig.ProxyInfo info = SharedConfig.addProxy(new SharedConfig.ProxyInfo(server, port, user, pass, secret));
            SharedConfig.currentProxy = info;
            MessagesController.getGlobalMainSettings().edit()
                    .putString("proxy_ip", info.address)
                    .putInt("proxy_port", info.port)
                    .putString("proxy_user", info.username)
                    .putString("proxy_pass", info.password)
                    .putString("proxy_secret", info.secret)
                    .putBoolean("proxy_enabled", true)
                    .commit();
            ConnectionsManager.setProxySettings(true, info.address, info.port, info.username, info.password, info.secret);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
            toast("Прокси включён");
        } catch (Exception e) {
            toast("Не получилось разобрать ссылку");
        }
    }

    private static String orEmpty(String s) {
        return s == null ? "" : s;
    }

    // ---------------------------------------------------------------- темы

    private static final String[] THEME_NAMES = {"Мёд", "Ночь", "Океан", "Лес", "Сакура"};
    private static final int[][] THEME_COLORS = {
            {0xFF2B2113, 0xFFF2A60C},
            {0xFF0E0E12, 0xFF7C5CFF},
            {0xFF0F2233, 0xFF2FB4D6},
            {0xFF142019, 0xFF5DBB63},
            {0xFFFFF0F4, 0xFFE8618C}
    };

    private void showThemePresets() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Готовые темы");
        b.setItems(THEME_NAMES, (dialog, which) -> applyTheme(THEME_COLORS[which][0], THEME_COLORS[which][1]));
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void showCustomTheme() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        EditText bg = hexInput(ctx, "Фон, например #101820");
        EditText accent = hexInput(ctx, "Акцент, например #F2A60C");
        root.addView(bg);
        root.addView(accent);
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Своя тема");
        b.setView(root);
        b.setPositiveButton("Применить", (dialog, which) -> {
            try {
                applyTheme(Color.parseColor(bg.getText().toString().trim()),
                        Color.parseColor(accent.getText().toString().trim()));
            } catch (Exception e) {
                toast("Не получилось разобрать цвет. Пример: #F2A60C");
            }
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private EditText hexInput(Context ctx, String hint) {
        EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        e.setHintTextColor(Theme.getColor(Theme.key_dialogTextGray2));
        return e;
    }

    /** Из двух цветов строит цвета всех частей; текст подбирается по яркости фона. */
    private void applyTheme(int bg, int accent) {
        int text = readableOn(bg);
        int inBubble = mix(bg, text, 0.10f);
        int outBubble = mix(bg, accent, 0.45f);
        int panel = mix(bg, text, 0.05f);
        // порядок как в HoneyMod.ROLE_IDS
        int[] c = {accent, readableOn(accent), bg, mix(bg, text, 0.08f), text, inBubble, outBubble,
                readableOn(inBubble), readableOn(outBubble), panel, text, text, mix(text, bg, 0.35f)};
        for (int i = 0; i < c.length; i++) {
            HoneyMod.setRoleColor(i, c[i]);
        }
        HoneyMod.setAccent(accent);
        colorChanged();
        toast("Тема применена");
    }

    private static int mix(int a, int b, float t) {
        return androidx.core.graphics.ColorUtils.blendARGB(a, b, t);
    }

    private static int readableOn(int bg) {
        return androidx.core.graphics.ColorUtils.calculateLuminance(bg) > 0.35 ? 0xFF111111 : 0xFFFFFFFF;
    }

    // ---------------------------------------------------------------- теги контактов

    private void showTagContacts() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        java.util.ArrayList<Long> ids = new java.util.ArrayList<>();
        java.util.ArrayList<CharSequence> names = new java.util.ArrayList<>();
        for (org.telegram.tgnet.TLRPC.TL_contact c : org.telegram.messenger.ContactsController.getInstance(currentAccount).contacts) {
            org.telegram.tgnet.TLRPC.User u = MessagesController.getInstance(currentAccount).getUser(c.user_id);
            if (u == null) continue;
            String name = org.telegram.messenger.ContactsController.formatName(u.first_name, u.last_name);
            String tag = HoneyMod.getTag(u.id);
            ids.add(u.id);
            names.add(tag.isEmpty() ? name : name + " [" + tag + "]");
        }
        if (ids.isEmpty()) {
            toast("Контакты ещё не загрузились");
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Кому поставить тег");
        b.setItems(names.toArray(new CharSequence[0]), (dialog, which) -> showTagInput(ids.get(which)));
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    private void showTagInput(long userId) {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        EditText edit = hexInput(ctx, "Тег, например: школа");
        edit.setText(HoneyMod.getTag(userId));
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Тег контакта");
        b.setView(edit);
        b.setPositiveButton("Сохранить", (dialog, which) -> {
            HoneyMod.setTag(userId, edit.getText().toString());
            toast("Сохранено. Открой список чатов заново");
        });
        b.setNegativeButton("Отмена", null);
        showDialog(b.create());
    }

    // ---------------------------------------------------------------- адаптер

    private class ListAdapter extends RecyclerListView.SelectionAdapter {

        private final Context context;

        ListAdapter(Context context) {
            this.context = context;
        }

        @Override
        public int getItemCount() {
            return rowCount;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int t = holder.getItemViewType();
            return t == TYPE_CHECK || t == TYPE_VALUE;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case TYPE_HEADER:
                    view = new HeaderCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_CHECK:
                    view = new TextCheckCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_VALUE:
                    view = new TextSettingsCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_INFO:
                    view = new TextInfoPrivacyCell(context);
                    view.setBackgroundDrawable(Theme.getThemedDrawableByKey(context, R.drawable.greydivider, Theme.key_windowBackgroundGrayShadow));
                    break;
                default:
                    view = new ShadowSectionCell(context);
                    break;
            }
            view.setLayoutParams(new RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell cell = (HeaderCell) holder.itemView;
                    if (position == proxyHeaderRow) cell.setText("Прокси");
                    else if (position == ghostHeaderRow) cell.setText("Режим призрака");
                    else if (position == lookHeaderRow) cell.setText("Внешний вид");
                    else if (position == colorsHeaderRow) cell.setText("Цвета интерфейса");
                    else if (position == honeyHeaderRow) cell.setText("Мёд");
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == ghostAllRow) {
                        cell.setTextAndValueAndCheck("Режим призрака", "Включает всё ниже: читаешь, а тебя не видно", HoneyMod.ghostRead && HoneyMod.ghostTyping && HoneyMod.ghostOnline && HoneyMod.ghostStories, true, true);
                    } else if (position == ghostReadRow) {
                        cell.setTextAndValueAndCheck("Не отмечать прочитанным", "Собеседник не увидит «прочитано», голосовые не станут «прослушанными»", HoneyMod.ghostRead, true, true);
                    } else if (position == ghostTypingRow) {
                        cell.setTextAndValueAndCheck("Не показывать «печатает…»", "Статусы набора, записи голосового и кружка не уходят", HoneyMod.ghostTyping, true, true);
                    } else if (position == ghostOnlineRow) {
                        cell.setTextAndValueAndCheck("Скрыть «в сети»", "Приложение не сообщает серверу, что вы онлайн", HoneyMod.ghostOnline, true, true);
                    } else if (position == ghostStoriesRow) {
                        cell.setTextAndValueAndCheck("Тихий просмотр историй", "Автор не увидит, что вы смотрели историю", HoneyMod.ghostStories, true, false);
                    } else if (position == keepDeletedRow) {
                        cell.setTextAndValueAndCheck("Сохранять удалённые", "Удалённые собеседником сообщения не пропадают из чата", HoneyMod.keepDeleted, true, true);
                    } else if (position == funnyTypingRow) {
                        cell.setTextAndValueAndCheck("Смешное «печатает»", "Шуточный текст вместо «печатает…» в личных чатах", HoneyMod.funnyTyping, true, true);
                    } else if (position == keepOnceRow) {
                        cell.setTextAndValueAndCheck("Одноразовые как обычные", "Сообщения с огоньком не сгорают после просмотра и открываются как обычные", HoneyMod.keepOnce, true, true);
                    } else if (position == fakeGiftHideRow) {
                        cell.setTextAndValueAndCheck("Прятать «fake gift» у себя", "Вы не видите подпись на своём экране, получатель видит её всегда", HoneyMod.fakeGiftHideLabelForMe, true, true);
                    } else if (position == editHistoryRow) {
                        cell.setTextAndValueAndCheck("История изменений", "Стрелочка у изменённых сообщений (чужих и ваших): что было и что стало", HoneyMod.editHistory, true, false);
                    }
                    break;
                }
                case TYPE_VALUE: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    if (position == contactTagRow) {
                        cell.setText("Теги контактов", true);
                    } else if (position == themePresetRow) {
                        cell.setText("Готовые темы", true);
                    } else if (position == themeCustomRow) {
                        cell.setText("Своя тема: фон и акцент", true);
                    } else if (position == proxyAddRow) {
                        cell.setText("Добавить по ссылке", true);
                    } else if (position == proxyListRow) {
                        cell.setText("Мои прокси-серверы", false);
                    } else if (position == fontRow) {
                        cell.setTextAndValue("Шрифт", HoneyMod.fontTitle(), true);
                    } else if (position == colorRow) {
                        int c = HoneyMod.accentColor;
                        cell.setTextAndValue("Цвет акцента", c == 0 ? "По умолчанию" : String.format("#%06X", c & 0xFFFFFF), true);
                    } else if (position == iconRow) {
                        cell.setTextAndValue("Иконка приложения", currentIconTitle(), false);
                    } else if (position >= roleRowStart && position < roleRowStart + HoneyMod.ROLE_IDS.length) {
                        int ri = position - roleRowStart;
                        int rc = HoneyMod.getRoleColor(ri);
                        cell.setTextAndValue(HoneyMod.ROLE_TITLES[ri], rc == 0 ? "По умолчанию" : String.format("#%06X", rc & 0xFFFFFF), true);
                    } else if (position == colorsResetRow) {
                        cell.setTextAndValue("Сбросить все цвета интерфейса", "", false);
                    } else if (position == deletedModeRow) {
                        cell.setTextAndValue("Как помечать удалённые", HoneyMod.DELETED_MODES[HoneyMod.deletedMode], true);
                    } else if (position == deletedLabelRow) {
                        cell.setTextAndValue("Текст метки", HoneyMod.deletedLabel, true);
                    } else if (position == onceModeRow) {
                        cell.setTextAndValue("Как помечать одноразовые", HoneyMod.ONCE_MODES[HoneyMod.onceMode], true);
                    } else if (position == onceLabelRow) {
                        cell.setTextAndValue("Текст метки (одноразовые)", HoneyMod.onceLabel, true);
                    }
                    break;
                }
                case TYPE_INFO: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    if (position == proxyInfoRow) {
                        cell.setText("Вставьте ссылку tg://proxy, tg://socks или t.me/proxy. В списке серверов можно переключаться и отключать прокси.");
                    } else if (position == ghostInfoRow) {
                        cell.setText("Работает на уровне запросов к серверу: пока режим включён, соответствующие запросы не отправляются. В самом приложении чат выглядит прочитанным, а после синхронизации счётчик может вернуться. Когда вы сами отправляете сообщение, Telegram может отметить чат прочитанным и показать вас в сети.");
                    } else if (position == lookInfoRow) {
                        cell.setText("Шрифт применяется после перезапуска приложения: он меняет текст сообщений и жирный текст интерфейса. Цвет акцента красит ссылки, кнопки, переключатели и ваши сообщения.");
                    } else if (position == colorsInfoRow) {
                        cell.setText("Выберите часть интерфейса и цвет из палитры или впишите свой HEX. Применяется сразу. «Цвет акцента» выше красит ссылки, кнопки и переключатели; цвет конкретной части имеет приоритет над акцентом. Если у вас тема с градиентными исходящими сообщениями, их цвет может не смениться.");
                    } else if (position == honeyInfoRow) {
                        cell.setText("Одноразовые: мод не отправляет серверу «просмотрено», поэтому сообщение остаётся и на других устройствах. Если файла нет в кэше, а сервер не отдаёт его без отметки «просмотрено», открыть не получится. Стрелочка появляется у сообщений, изменённых после установки мода. Для правок, сделанных раньше, истории нет. Если старой версии сообщения не было в базе Telegram на устройстве, правка не запишется.");
                    }
                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == proxyHeaderRow || position == ghostHeaderRow || position == lookHeaderRow || position == colorsHeaderRow || position == honeyHeaderRow) {
                return TYPE_HEADER;
            } else if (position == ghostAllRow || position == ghostReadRow || position == ghostTypingRow || position == ghostOnlineRow || position == ghostStoriesRow
                    || position == keepDeletedRow || position == funnyTypingRow || position == editHistoryRow || position == keepOnceRow || position == fakeGiftHideRow) {
                return TYPE_CHECK;
            } else if (position == contactTagRow || position == themePresetRow || position == themeCustomRow || position == proxyAddRow || position == proxyListRow || position == fontRow || position == colorRow || position == iconRow || position == colorsResetRow
                    || position == deletedModeRow || position == deletedLabelRow
                    || position == onceModeRow || position == onceLabelRow
                    || (position >= roleRowStart && position < roleRowStart + HoneyMod.ROLE_IDS.length)) {
                return TYPE_VALUE;
            } else if (position == proxyInfoRow || position == ghostInfoRow || position == lookInfoRow || position == colorsInfoRow || position == honeyInfoRow) {
                return TYPE_INFO;
            }
            return TYPE_SHADOW;
        }
    }
}
