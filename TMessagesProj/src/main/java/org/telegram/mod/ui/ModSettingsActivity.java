package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import org.telegram.mod.links.SecretStore;
import android.app.TimePickerDialog;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.mod.ModFlags;
import org.telegram.mod.backup.ModBackup;
import org.telegram.mod.camera.RoundCameraPreference;
import org.telegram.mod.folders.FolderTree;
import org.telegram.mod.notifications.NotificationRules;
import org.telegram.mod.notifications.QuietHours;
import org.telegram.mod.search.SettingsSearch;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.CacheControlActivity;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.DataSettingsActivity;
import org.telegram.ui.FiltersSetupActivity;
import org.telegram.ui.LiteModeSettingsActivity;
import org.telegram.ui.NotificationsSettingsActivity;
import org.telegram.ui.PasscodeActivity;
import org.telegram.ui.PrivacySettingsActivity;
import org.telegram.ui.RoundVideoSettingsActivity;
import org.telegram.ui.ThemeActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Mod settings: a list of sections, each section a list of entries, with search across all of them. */
public class ModSettingsActivity extends UniversalFragment {

    private static final String[] SECTIONS = {"Интерфейс", "Чаты", "Сообщения", "Медиа", "Уведомления",
            "Приватность", "Папки", "Производительность", "Дополнительные функции", "Безопасность"};

    private static final int ID_SEARCH = 1;
    private static final int ID_RESET = 2;
    private static final int ID_SECTION = 100;
    private static final int ID_ENTRY = 1000;

    private static final String[] CAMERA_NAMES = {"Последняя", "Фронтальная", "Основная"};
    private static final String[] CATEGORY_NAMES = {"Без звука для личных чатов", "Без звука для групп", "Без звука для каналов"};

    private interface Value {
        String get();
    }

    private static final class Entry {
        final int section;
        final String title;
        final String keywords;
        final Value value;
        final Runnable action;

        Entry(int section, String title, String keywords, Value value, Runnable action) {
            this.section = section;
            this.title = title;
            this.keywords = keywords;
            this.value = value;
            this.action = action;
        }
    }

    private final int section;
    private String query = "";
    private final List<Entry> entries = new ArrayList<>();

    public ModSettingsActivity() {
        this(-1);
    }

    private ModSettingsActivity(int section) {
        this.section = section;
    }

    private void add(int section, String title, String keywords, Value value, Runnable action) {
        entries.add(new Entry(section, title, keywords, value, action));
    }

    private void buildEntries() {
        entries.clear();
        add(0, ModText.t("Темы оформления"), "цвет ночной дизайн", null, () -> presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC)));
        add(0, ModText.t("Анимации"), "эффекты стикеры", null, () -> presentFragment(new LiteModeSettingsActivity()));
        add(2, ModText.t("Команды в чате"), "mute anim антиспам спам", () -> onOff(ModFlags.COMMANDS), this::toggleCommands);
        add(2, ModText.t("Анимации в чате"), "кадры создать эмодзи", null, () -> presentFragment(new AnimationsActivity()));
        add(1, ModText.t("Локальные папки"), "организация чатов", null, () -> presentFragment(new FoldersActivity(FolderTree.ROOT)));
        add(2, ModText.t("Закладки"), "сохраненные сообщения", null, () -> presentFragment(new BookmarksActivity()));
        add(3, ModText.t("Камера в начале кружка"), "видеосообщение фронтальная задняя", () -> ModText.t(CAMERA_NAMES[Math.abs(RoundCameraPreference.get() % 3)]), this::chooseCamera);
        add(3, ModText.t("Спрашивать камеру перед кружком"), "выбор передняя задняя кнопка", () -> onOff(ModFlags.ASK_ROUND_CAMERA), () -> toggle(ModFlags.ASK_ROUND_CAMERA));
        add(3, ModText.t("Качество кружков"), "видеосообщение разрешение битрейт", null, () -> presentFragment(new RoundVideoSettingsActivity()));
        add(3, ModText.t("Автозагрузка и качество"), "фото видео документы wifi мобильный", null, () -> presentFragment(new DataSettingsActivity()));
        add(3, ModText.t("Менеджер кэша"), "память очистить по чатам файлы", null, () -> presentFragment(new CacheControlActivity()));
        add(4, ModText.t("Тихие часы"), "без звука ночь расписание", () -> QuietHours.isEnabled() ? ModText.t("Вкл.") : ModText.t("Выкл."), () -> {
            QuietHours.setEnabled(!QuietHours.isEnabled());
            refresh();
        });
        add(4, ModText.t("Тихие часы: начало"), "время", () -> time(QuietHours.start()), () -> pickTime(true));
        add(4, ModText.t("Тихие часы: конец"), "время", () -> time(QuietHours.end()), () -> pickTime(false));
        for (int i = 0; i < 3; i++) {
            int category = i;
            add(4, ModText.t(CATEGORY_NAMES[i]), ModText.t("временно отключить категория"), () -> until(category), () -> chooseMute(category));
        }
        add(4, ModText.t("Тихие слова"), "фильтр уведомлений", () -> NotificationRules.keywords().isEmpty() ? ModText.t("Нет") : NotificationRules.keywords(),
                () -> ModDialogs.ask(this, ModText.t("Слова через запятую"), NotificationRules.keywords(), false, words -> {
                    NotificationRules.setKeywords(words.trim());
                    refresh();
                }));
        add(4, ModText.t("Звуки и уведомления чатов"), "мелодия", null, () -> presentFragment(new NotificationsSettingsActivity()));
        add(5, ModText.t("Скрывать текст в уведомлениях"), "экран блокировки содержимое", () -> onOff(ModFlags.HIDE_NOTIFICATION_TEXT), () -> toggle(ModFlags.HIDE_NOTIFICATION_TEXT));
        add(5, ModText.t("Конфиденциальность Telegram"), "онлайн прочитано номер блокировка", null, () -> presentFragment(new PrivacySettingsActivity()));
        add(6, ModText.t("Локальные папки"), "вложенные", null, () -> presentFragment(new FoldersActivity(FolderTree.ROOT)));
        add(6, ModText.t("Папки Telegram"), "фильтры вкладки", null, () -> presentFragment(new FiltersSetupActivity()));
        add(7, ModText.t("Энергосбережение"), "производительность батарея анимации", null, () -> presentFragment(new LiteModeSettingsActivity()));
        add(8, ModText.t("Статистика"), "количество чатов непрочитанные", null, () -> presentFragment(new StatsActivity()));
        add(8, ModText.t("Скопировать резервную копию"), "backup экспорт настройки восстановление", null, this::createBackup);
        add(8, ModText.t("Восстановить из буфера"), "backup импорт настройки", null, this::restoreBackup);
        add(9, ModText.t("Проверка ссылок"), "сканер скример вирус фишинг флажок", () -> onOff(ModFlags.LINK_CHECK), () -> toggle(ModFlags.LINK_CHECK));
        add(9, ModText.t("Ключ VirusTotal"), "api скан сканер ссылки", () -> SecretStore.load().isEmpty() ? ModText.t("Нет") : ModText.t("Вкл."),
                () -> ModDialogs.ask(this, ModText.t("Ключ VirusTotal (пусто: удалить). Адреса внешних ссылок, которые вы нажимаете, будут отправляться в VirusTotal."), "", true, value -> {
                    if (!SecretStore.save(value.trim())) ModDialogs.message(this, ModText.t("Не удалось сохранить ключ."));
                    refresh();
                }));
        add(9, ModText.t("Код-пароль и биометрия"), "pin отпечаток блокировка приложения скрыть", null, () -> presentFragment(PasscodeActivity.determineOpenFragment()));
    }

    @Override
    protected CharSequence getTitle() {
        return section < 0 ? ModText.t("Настройки мода") : ModText.t(SECTIONS[section]);
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        buildEntries();
        if (section < 0) {
            items.add(UItem.asButton(ID_SEARCH, ModText.t("Поиск по настройкам"), query.isEmpty() ? "" : query));
            items.add(UItem.asShadow(null));
        }
        if (section < 0 && query.isEmpty()) {
            for (int i = 0; i < SECTIONS.length; i++) {
                items.add(UItem.asButton(ID_SECTION + i, ModText.t(SECTIONS[i])));
            }
            items.add(UItem.asShadow(null));
            items.add(UItem.asButton(ID_RESET, ModText.t("Сбросить настройки мода")));
            items.add(UItem.asShadow(ModText.t("Папки и закладки при сбросе не удаляются.")));
            return;
        }
        int found = 0;
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            boolean visible = section >= 0 ? e.section == section
                    : SettingsSearch.matches(query, e.title + " " + e.keywords + " " + ModText.t(SECTIONS[e.section]));
            if (!visible) continue;
            found++;
            items.add(e.value == null
                    ? UItem.asButton(ID_ENTRY + i, e.title)
                    : UItem.asButton(ID_ENTRY + i, e.title, e.value.get()));
        }
        items.add(UItem.asShadow(found == 0 ? ModText.t("Ничего не найдено.") : null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_ENTRY) {
            int index = item.id - ID_ENTRY;
            if (index < entries.size()) entries.get(index).action.run();
        } else if (item.id >= ID_SECTION) {
            presentFragment(new ModSettingsActivity(item.id - ID_SECTION));
        } else if (item.id == ID_SEARCH) {
            ModDialogs.ask(this, ModText.t("Поиск по настройкам"), query, false, value -> {
                query = value.trim();
                refresh();
            });
        } else if (item.id == ID_RESET) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setTitle(ModText.t("Сбросить настройки мода?"));
            builder.setPositiveButton(ModText.t("Сбросить"), (dialog, which) -> {
                RoundCameraPreference.reset();
                QuietHours.reset();
                NotificationRules.reset();
                ModFlags.reset();
                SecretStore.save("");
                refresh();
            });
            builder.setNegativeButton(ModText.t("Отмена"), null);
            showDialog(builder.create());
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void refresh() {
        if (listView != null) listView.adapter.update(true);
    }

    private static String onOff(String flag) {
        return ModFlags.is(flag) ? ModText.t("Вкл.") : ModText.t("Выкл.");
    }

    private void toggle(String flag) {
        ModFlags.set(flag, !ModFlags.is(flag));
        refresh();
    }

    private void toggleCommands() {
        if (ModFlags.is(ModFlags.COMMANDS)) {
            toggle(ModFlags.COMMANDS);
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(ModText.t("Включить команды?"));
        builder.setMessage(ModText.t(".mute10 — 10 секунд без звука. Сообщения, видео и стикеры собеседника за это время и за минуту до команды удаляются безвозвратно У ОБОИХ. Только в личных чатах.\n\n.anim сон — отправляет сообщение и меняет его по кадрам."));
        builder.setPositiveButton(ModText.t("Включить"), (dialog, which) -> toggle(ModFlags.COMMANDS));
        builder.setNegativeButton(ModText.t("Отмена"), null);
        showDialog(builder.create());
    }

    private void chooseCamera() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(ModText.t("Камера в начале кружка"));
        builder.setItems(ModText.all(CAMERA_NAMES), (dialog, which) -> {
            RoundCameraPreference.set(which);
            refresh();
        });
        showDialog(builder.create());
    }

    private void chooseMute(int category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(ModText.t(CATEGORY_NAMES[category]));
        long[] hours = {0, 1, 8, 24};
        builder.setItems(new CharSequence[]{ModText.t("Выключить"), ModText.t("На 1 час"), ModText.t("На 8 часов"), ModText.t("На сутки")}, (dialog, which) -> {
            NotificationRules.mute(category, hours[which] * 3_600_000L);
            refresh();
        });
        showDialog(builder.create());
    }

    private void pickTime(boolean start) {
        int minutes = start ? QuietHours.start() : QuietHours.end();
        showDialog(new TimePickerDialog(getParentActivity(), (picker, hour, minute) -> {
            if (start) {
                QuietHours.setStart(hour * 60 + minute);
            } else {
                QuietHours.setEnd(hour * 60 + minute);
            }
            refresh();
        }, minutes / 60, minutes % 60, true));
    }

    private void createBackup() {
        long userId = getUserConfig().getClientUserId();
        ModDialogs.ask(this, ModText.t("Пароль копии (от 8 символов)"), "", true, password -> {
            if (password.length() < 8) {
                ModDialogs.message(this, ModText.t("Пароль слишком короткий."));
                return;
            }
            Utilities.globalQueue.postRunnable(() -> {
                String result = null;
                try {
                    result = ModBackup.create(userId, password.toCharArray());
                } catch (Exception e) {
                    org.telegram.messenger.FileLog.e(e);
                }
                String backup = result;
                AndroidUtilities.runOnUIThread(() -> {
                    if (backup != null && AndroidUtilities.addToClipboard(backup)) {
                        ModDialogs.message(this, ModText.t("Копия в буфере обмена. Вставьте её в «Избранное». Без пароля восстановить нельзя."));
                    } else {
                        ModDialogs.message(this, ModText.t("Не удалось создать копию."));
                    }
                });
            });
        });
    }

    private void restoreBackup() {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getParentActivity().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
        CharSequence text = clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).getText();
        if (text == null) {
            ModDialogs.message(this, ModText.t("Сначала скопируйте резервную копию."));
            return;
        }
        String backup = text.toString();
        long userId = getUserConfig().getClientUserId();
        ModDialogs.ask(this, ModText.t("Пароль копии (настройки будут заменены)"), "", true, password -> Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            try {
                ModBackup.restore(userId, backup, password.toCharArray());
                ok = true;
            } catch (Exception e) {
                org.telegram.messenger.FileLog.e(e);
            }
            boolean restored = ok;
            AndroidUtilities.runOnUIThread(() -> {
                refresh();
                ModDialogs.message(this, restored ? ModText.t("Восстановлено.") : ModText.t("Неверный пароль или это не копия."));
            });
        }));
    }

    private static String until(int category) {
        long until = NotificationRules.mutedUntil(category);
        return until <= System.currentTimeMillis() ? ModText.t("Выкл.")
                : ModText.t("до") + " " + new SimpleDateFormat("d.MM HH:mm", Locale.US).format(new Date(until));
    }

    private static String time(int minutes) {
        return String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60);
    }
}
