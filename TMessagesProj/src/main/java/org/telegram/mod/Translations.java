package org.telegram.mod;

import java.util.HashMap;
import java.util.Map;

/** Russian is the key; Ukrainian has its own column, every other language gets English. */
public final class Translations {
    private static final Map<String, String[]> table = new HashMap<>();

    private static void add(String russian, String ukrainian, String english) {
        table.put(russian, new String[]{ukrainian, english});
    }

    static {
        add("Закладки", "Закладки", "Bookmarks");
        add("Избранное", "Збережене", "Saved Messages");
        add("Сообщение без текста", "Повідомлення без тексту", "Message without text");
        add("Пока пусто. Нажмите на сообщение в чате и выберите «В закладки».", "Поки порожньо. Натисніть на повідомлення в чаті й виберіть «У закладки».", "Nothing yet. Tap a message in a chat and choose \"Bookmark\".");
        add("Долгое нажатие — удалить закладку.", "Довге натискання — видалити закладку.", "Long press to remove a bookmark.");
        add("Удалить закладку?", "Видалити закладку?", "Remove bookmark?");
        add("Само сообщение останется в чате.", "Саме повідомлення залишиться в чаті.", "The message itself stays in the chat.");
        add("Удалить", "Видалити", "Delete");
        add("Отмена", "Скасувати", "Cancel");
        add("Синий", "Синій", "Blue");
        add("Красный", "Червоний", "Red");
        add("Оранжевый", "Помаранчевий", "Orange");
        add("Зелёный", "Зелений", "Green");
        add("Фиолетовый", "Фіолетовий", "Purple");
        add("Серый", "Сірий", "Gray");
        add("Личные", "Особисті", "Private");
        add("Боты", "Боти", "Bots");
        add("Группы", "Групи", "Groups");
        add("Каналы", "Канали", "Channels");
        add("Только непрочитанные", "Лише непрочитані", "Unread only");
        add("Локальные папки", "Локальні папки", "Local folders");
        add("Папки", "Папки", "Folders");
        add("+ Создать папку", "+ Створити папку", "+ New folder");
        add("Папки хранятся только на этом устройстве. Папки Telegram и сами чаты не меняются.", "Папки зберігаються лише на цьому пристрої. Папки Telegram і самі чати не змінюються.", "Folders are stored only on this device. Telegram folders and chats are not changed.");
        add("Чаты", "Чати", "Chats");
        add("+ Добавить чат", "+ Додати чат", "+ Add chat");
        add("Долгое нажатие на чат: убрать или переместить. Автодобавление по типу видит только уже загруженные чаты.", "Довге натискання на чат: прибрати або перемістити. Автододавання за типом бачить лише вже завантажені чати.", "Long press a chat to remove or move it. Auto-add only sees chats already loaded.");
        add("Папка", "Папка", "Folder");
        add("Переименовать", "Перейменувати", "Rename");
        add("Цвет", "Колір", "Color");
        add("Автодобавление по типу", "Автододавання за типом", "Auto-add by type");
        add("Добавлять по словам в названии", "Додавати за словами в назві", "Auto-add by words in the name");
        add("Нет", "Немає", "None");
        add("Поднять в списке", "Підняти в списку", "Move up");
        add("Опустить в списке", "Опустити в списку", "Move down");
        add("Удалить папку", "Видалити папку", "Delete folder");
        add("Новая папка", "Нова папка", "New folder");
        add("Цвет папки", "Колір папки", "Folder color");
        add("Слова через запятую", "Слова через кому", "Words separated by commas");
        add("Удалить папку?", "Видалити папку?", "Delete folder?");
        add("Вложенные папки тоже будут удалены. Чаты и переписка останутся.", "Вкладені папки теж буде видалено. Чати та листування залишаться.", "Nested folders are deleted too. Chats and messages stay.");
        add("Убрать из папки", "Прибрати з папки", "Remove from folder");
        add("Переместить в", "Перемістити в", "Move to");
        add("Этот чат попал сюда автоматически. Отключите «Автодобавление по типу».", "Цей чат потрапив сюди автоматично. Вимкніть «Автододавання за типом».", "This chat was added automatically. Turn off auto-add.");
        add("Чат", "Чат", "Chat");
        add("Выкл.", "Вимк.", "Off");
        add("Сохранить", "Зберегти", "Save");
        add("Интерфейс", "Інтерфейс", "Interface");
        add("Сообщения", "Повідомлення", "Messages");
        add("Медиа", "Медіа", "Media");
        add("Уведомления", "Сповіщення", "Notifications");
        add("Приватность", "Приватність", "Privacy");
        add("Производительность", "Продуктивність", "Performance");
        add("Дополнительные функции", "Додаткові функції", "Extra features");
        add("Безопасность", "Безпека", "Security");
        add("Последняя", "Остання", "Last used");
        add("Фронтальная", "Фронтальна", "Front");
        add("Основная", "Основна", "Back");
        add("Без звука для личных чатов", "Без звуку для особистих чатів", "Mute private chats");
        add("Без звука для групп", "Без звуку для груп", "Mute groups");
        add("Без звука для каналов", "Без звуку для каналів", "Mute channels");
        add("Темы оформления", "Теми оформлення", "Themes");
        add("Анимации", "Анімації", "Animations");
        add("Команды в чате", "Команди в чаті", "Chat commands");
        add("Анимации в чате", "Анімації в чаті", "Chat animations");
        add("Камера в начале кружка", "Камера на початку кружка", "Round video starting camera");
        add("Спрашивать камеру перед кружком", "Запитувати камеру перед кружком", "Ask for camera before round video");
        add("Качество кружков", "Якість кружків", "Round video quality");
        add("Автозагрузка и качество", "Автозавантаження та якість", "Auto-download and quality");
        add("Менеджер кэша", "Менеджер кешу", "Storage manager");
        add("Тихие часы", "Тихі години", "Quiet hours");
        add("Вкл.", "Увімк.", "On");
        add("Тихие часы: начало", "Тихі години: початок", "Quiet hours: start");
        add("Тихие часы: конец", "Тихі години: кінець", "Quiet hours: end");
        add("временно отключить категория", "тимчасово вимкнути категорія", "temporarily mute category");
        add("Проверка ссылок", "Перевірка посилань", "Link check");
        add("Ключ VirusTotal", "Ключ VirusTotal", "VirusTotal key");
        add("Ключ VirusTotal (пусто: удалить). Адреса внешних ссылок, которые вы нажимаете, будут отправляться в VirusTotal.", "Ключ VirusTotal (порожньо: видалити). Адреси зовнішніх посилань, на які ви натискаєте, надсилатимуться до VirusTotal.", "VirusTotal key (empty removes it). Addresses of external links you tap will be sent to VirusTotal.");
        add("Не удалось сохранить ключ.", "Не вдалося зберегти ключ.", "Could not save the key.");
        add("➤ Ведёт в Telegram", "➤ Веде в Telegram", "➤ Leads to Telegram");
        add("🌐 Ведёт на сторонний сайт", "🌐 Веде на сторонній сайт", "🌐 Leads to an external site");
        add("опасной считают", "небезпечним вважають", "flagged malicious by");
        add("подозрительной", "підозрілим", "suspicious by");
        add("Явных угроз не найдено. Это не гарантия безопасности.", "Явних загроз не знайдено. Це не гарантія безпеки.", "No obvious threats found. This is no guarantee of safety.");
        add("🔴 Опасная ссылка", "🔴 Небезпечне посилання", "🔴 Dangerous link");
        add("🟡 Подозрительная ссылка", "🟡 Підозріле посилання", "🟡 Suspicious link");
        add("Ссылка", "Посилання", "Link");
        add("Открыть", "Відкрити", "Open");
        add("Похоже на скример (по названию)", "Схоже на скример (за назвою)", "Looks like a screamer (by its name)");
        add("Сокращённая ссылка: настоящий адрес скрыт", "Скорочене посилання: справжню адресу приховано", "Shortened link: the real address is hidden");
        add("Вместо имени сайта числовой адрес", "Замість назви сайту числова адреса", "A numeric address instead of a site name");
        add("Необычные буквы в имени сайта", "Незвичні літери в назві сайту", "Unusual letters in the site name");
        add("Ссылка скачивает программу", "Посилання завантажує програму", "The link downloads a program");
        add("Сторонний сайт со словом telegram в имени", "Сторонній сайт зі словом telegram у назві", "External site with \"telegram\" in its name");
        add("Адрес замаскирован знаком @", "Адресу замасковано знаком @", "The address is disguised with @");
        add("В имени сайта смешаны разные алфавиты", "У назві сайту змішано різні абетки", "Different alphabets are mixed in the site name");
        add("Имя сайта подделано под Telegram", "Назву сайту підроблено під Telegram", "The site name imitates Telegram");
        add("Текст ссылки показывает один сайт, а ведёт на другой", "Текст посилання показує один сайт, а веде на інший", "The link text shows one site but leads to another");
        add("эта ссылка ему неизвестна", "це посилання йому невідоме", "does not know this link");
        add("ключ не принят", "ключ не прийнято", "the key was rejected");
        add("превышен лимит запросов", "перевищено ліміт запитів", "request limit reached");
        add("не удалось проверить", "не вдалося перевірити", "could not check");
        add("Тихие слова", "Тихі слова", "Silent words");
        add("Звуки и уведомления чатов", "Звуки та сповіщення чатів", "Chat sounds and notifications");
        add("Скрывать текст в уведомлениях", "Приховувати текст у сповіщеннях", "Hide text in notifications");
        add("Конфиденциальность Telegram", "Конфіденційність Telegram", "Telegram privacy");
        add("Папки Telegram", "Папки Telegram", "Telegram folders");
        add("Энергосбережение", "Енергозбереження", "Power saving");
        add("Статистика", "Статистика", "Statistics");
        add("Скопировать резервную копию", "Скопіювати резервну копію", "Copy backup");
        add("Восстановить из буфера", "Відновити з буфера", "Restore from clipboard");
        add("Код-пароль и биометрия", "Код-пароль і біометрія", "Passcode and biometrics");
        add("Настройки мода", "Налаштування мода", "Mod settings");
        add("Поиск по настройкам", "Пошук у налаштуваннях", "Search settings");
        add("Сбросить настройки мода", "Скинути налаштування мода", "Reset mod settings");
        add("Папки и закладки при сбросе не удаляются.", "Папки та закладки під час скидання не видаляються.", "Folders and bookmarks are kept.");
        add("Ничего не найдено.", "Нічого не знайдено.", "Nothing found.");
        add("Сбросить настройки мода?", "Скинути налаштування мода?", "Reset mod settings?");
        add("Сбросить", "Скинути", "Reset");
        add("Включить команды?", "Увімкнути команди?", "Enable commands?");
        add(".mute10 — 10 секунд без звука. Сообщения, видео и стикеры собеседника за это время и за минуту до команды удаляются безвозвратно У ОБОИХ. Только в личных чатах.\n\n.anim сон — отправляет сообщение и меняет его по кадрам.", ".mute10 — 10 секунд без звуку. Повідомлення, відео та стікери співрозмовника за цей час і за хвилину до команди видаляються безповоротно В ОБОХ. Лише в особистих чатах.\n\n.anim сон — надсилає повідомлення й змінює його по кадрах.", ".mute10 mutes for 10 seconds. The other person's messages, videos and stickers sent in that time and in the minute before the command are permanently deleted FOR BOTH of you. Private chats only.\n\n.anim сон sends a message and edits it frame by frame.");
        add("Включить", "Увімкнути", "Enable");
        add("Выключить", "Вимкнути", "Turn off");
        add("На 1 час", "На 1 годину", "For 1 hour");
        add("На 8 часов", "На 8 годин", "For 8 hours");
        add("На сутки", "На добу", "For 24 hours");
        add("Пароль копии (от 8 символов)", "Пароль копії (від 8 символів)", "Backup password (8+ characters)");
        add("Пароль слишком короткий.", "Пароль занадто короткий.", "The password is too short.");
        add("Копия в буфере обмена. Вставьте её в «Избранное». Без пароля восстановить нельзя.", "Копія в буфері обміну. Вставте її в «Збережене». Без пароля відновити неможливо.", "The backup is in the clipboard. Paste it into Saved Messages. It cannot be restored without the password.");
        add("Не удалось создать копию.", "Не вдалося створити копію.", "Could not create the backup.");
        add("Сначала скопируйте резервную копию.", "Спочатку скопіюйте резервну копію.", "Copy the backup first.");
        add("Пароль копии (настройки будут заменены)", "Пароль копії (налаштування буде замінено)", "Backup password (settings will be replaced)");
        add("Восстановлено.", "Відновлено.", "Restored.");
        add("Неверный пароль или это не копия.", "Неправильний пароль або це не копія.", "Wrong password or not a backup.");
        add("до", "до", "until");
        add("Чатов с непрочитанным", "Чатів з непрочитаним", "Unread chats");
        add("Непрочитанных сообщений", "Непрочитаних повідомлень", "Unread messages");
        add("Локальных папок", "Локальних папок", "Local folders");
        add("Закладок", "Закладок", "Bookmarks");
        add("Учитываются только уже загруженные чаты.", "Враховуються лише вже завантажені чати.", "Only chats already loaded are counted.");
        add("+ Создать анимацию", "+ Створити анімацію", "+ New animation");
        add("Напишите в чате «.anim имя». Долгое нажатие здесь удаляет анимацию. Нужны включённые команды.", "Напишіть у чаті «.anim назва». Довге натискання тут видаляє анімацію. Потрібні увімкнені команди.", "Type \".anim name\" in a chat. Long press here to delete. Commands must be enabled.");
        add("Название анимации", "Назва анімації", "Animation name");
        add("Сколько кадров (2–20)", "Скільки кадрів (2–20)", "How many frames (2–20)");
        add("Нужно число от 2 до 20.", "Потрібне число від 2 до 20.", "Enter a number from 2 to 20.");
        add("Кадр", "Кадр", "Frame");
        add("Пустой кадр. Анимация не сохранена.", "Порожній кадр. Анімацію не збережено.", "Empty frame. The animation was not saved.");
        add("На 10 минут", "На 10 хвилин", "For 10 minutes");
        add("На 1 день", "На 1 день", "For 1 day");
        add("На 7 дней", "На 7 днів", "For 7 days");
        add("Без срока", "Без строку", "No end date");
        add("Разбанить сейчас", "Розблокувати зараз", "Unban now");
        add("Платные сообщения (звёзды)…", "Платні повідомлення (зірки)…", "Paid messages (Stars)…");
        add("бан до", "бан до", "banned until");
        add("Камера для кружка", "Камера для кружка", "Camera for round video");
        add("Команда .mute работает только в личном чате с собеседником", "Команда .mute працює лише в особистому чаті зі співрозмовником", ".mute works only in a private chat");
        add("Без звука, сообщения удаляются у обоих. Секунд", "Без звуку, повідомлення видаляються в обох. Секунд", "Muted, messages are deleted for both. Seconds");
        add("Нет анимации", "Немає анімації", "No animation");
        add("В этом чате анимация уже идёт", "У цьому чаті анімація вже йде", "An animation is already running here");
        add("Переключить", "Перемкнути", "Switch to");
        add("Достигнут лимит аккаунтов", "Досягнуто ліміт акаунтів", "Account limit reached");
        add("Бан с таймером", "Бан з таймером", "Timed ban");
        add("Добавлено в закладки", "Додано в закладки", "Bookmarked");
        add("В закладки", "У закладки", "Bookmark");
    }

    private Translations() {
    }

    public static boolean has(String russian) {
        return table.containsKey(russian);
    }

    public static String get(String language, String russian) {
        String[] row = table.get(russian);
        if (row == null || "ru".equals(language)) return russian;
        return "uk".equals(language) ? row[0] : row[1];
    }
}
