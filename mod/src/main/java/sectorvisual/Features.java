package sectorvisual;

import java.util.List;

public class Features {
    public record Feature(String id, String name, String tab, String info, List<Option> options) {}

    public static final String[] TABS = {"Все", "Косметика", "Эффекты", "HUD", "Визуал"};

    private static final String[] COLOR_IDS = {"ffffff", "55ff88", "55ccff", "ff5577", "ffdd55"};
    private static final String[] COLOR_NAMES = {"Белый", "Зелёный", "Голубой", "Розовый", "Жёлтый"};

    public static final Option WINGS = new Option("wings", "Крылья",
            new String[]{"none", "angel", "demon", "fairy", "tech"},
            new String[]{"Нет", "Ангел", "Демон", "Фея", "Техно"});
    public static final Option BACKPACK = new Option("backpack", "Рюкзак",
            new String[]{"none", "black", "brown", "red"},
            new String[]{"Нет", "Чёрный", "Коричневый", "Красный"});
    public static final Option CAPE = new Option("cape", "Плащ",
            new String[]{"none", "sector", "flame", "ocean", "night", "cat", "gg", "sleep", "custom"},
            new String[]{"Нет", "Сектор", "Пламя", "Океан", "Ночь", "Мем: кот", "Мем: GG", "Мем: сон", "Своя картинка"});
    public static final Option EMOTE = new Option("emote", "Эмоция",
            new String[]{"wave", "dance", "salute", "clap", "overclap", "sixseven", "floss", "dab",
                    "robot", "bodywave", "bow", "jump", "spin", "victory", "cry", "laugh", "heart",
                    "shrug", "flex", "moonwalk", "breakdance", "cheer", "think", "celebrate"},
            new String[]{"Привет", "Танец", "Честь", "Хлопки", "Хлопки над головой", "Six Seven", "Флосс",
                    "Даб", "Робот", "Волна", "Поклон", "Прыжки", "Вращение", "Победный крик", "Плач",
                    "Смех", "Сердце", "Пожать плечами", "Показать мышцы", "Лунная походка", "Брейк-данс",
                    "Ликование", "Раздумье", "Празднование"});
    public static final Option TRAIL = new Option("trail.type", "Частицы",
            new String[]{"flame", "heart", "snow", "soul"},
            new String[]{"Огонь", "Сердца", "Снег", "Души"});
    public static final Option HUD_COLOR = new Option("hud.color", "Цвет текста HUD", COLOR_IDS, COLOR_NAMES);
    public static final Option CROSS_COLOR = new Option("cross.color", "Цвет прицела", COLOR_IDS, COLOR_NAMES);
    public static final Option CROSS_SHAPE = new Option("cross.shape", "Форма",
            new String[]{"cross", "dot", "square"}, new String[]{"Крест", "Точка", "Квадрат"});
    public static final Option CROSS_SIZE = new Option("cross.size", "Размер",
            new String[]{"5", "8", "3"}, new String[]{"Средний", "Большой", "Малый"});
    public static final Option ZOOM = new Option("zoom.power", "Приближение (клавиша R)",
            new String[]{"3", "5", "8", "2"}, new String[]{"x3", "x5", "x8", "x2"});
    public static final Option DRONE_SOUND = new Option("drone.volume", "Громкость взрыва",
            new String[]{"1.0", "0.5", "0.2"}, new String[]{"Громко", "Средне", "Тихо"});
    public static final Option KILL_EFFECT = new Option("kill.effect", "Эффект убийства",
            KillEffects.IDS, KillEffects.NAMES);
    public static final Option TARGET_STYLE = new Option("target.style", "Стиль панели цели",
            new String[]{"classic", "compact", "bar"},
            new String[]{"Классический", "Компактный", "Полосы"});
    public static final Option SOUND_VOLUME = new Option("kill.sound.volume", "Громкость звука убийства",
            new String[]{"1.0", "0.5", "0.2"}, new String[]{"Громко", "Средне", "Тихо"});
    public static final Option HIT_SOUND_VOLUME = new Option("hit.sound.volume", "Громкость звука удара",
            new String[]{"1.0", "0.5", "0.2"}, new String[]{"Громко", "Средне", "Тихо"});
    public static final Option DEATH_SOUND_VOLUME = new Option("death.sound.volume", "Громкость звука смерти",
            new String[]{"1.0", "0.5", "0.2"}, new String[]{"Громко", "Средне", "Тихо"});

    public static final Option SWAP_SIZE = new Option("swap.size", "Секторов в круге",
            new String[]{"3", "4", "5"}, new String[]{"3", "4", "5"});

    public static final List<Feature> ALL = List.of(
            new Feature("cosmetics", "Косметика", "Косметика", "B: большой каталог", List.of()),
            new Feature("drone", "Шахед", "Эффекты", "Прилетает в убитого вами игрока", List.of(DRONE_SOUND)),
            new Feature("trail", "Следы", "Эффекты", "Частицы за игроком", List.of(TRAIL)),
            new Feature("fps", "FPS", "HUD", "Кадры в секунду", List.of(HUD_COLOR)),
            new Feature("ping", "Пинг", "HUD", "Задержка до сервера", List.of(HUD_COLOR)),
            new Feature("coords", "Координаты", "HUD", "X, Y, Z", List.of(HUD_COLOR)),
            new Feature("armor", "Броня", "HUD", "Надетые предметы", List.of()),
            new Feature("keys", "Клавиши", "HUD", "WASD, пробел, мышь", List.of(HUD_COLOR)),
            new Feature("crosshair", "Прицел", "Визуал", "Свой прицел", List.of(CROSS_SHAPE, CROSS_COLOR, CROSS_SIZE)),
            new Feature("zoom", "Зум", "Визуал", "Удерживайте R", List.of(ZOOM)),
            new Feature("fullbright", "Полная яркость", "Визуал", "Видно в темноте", List.of()),
            new Feature("target", "Панель цели", "HUD", "Ник, здоровье, предмет, зелье", List.of(TARGET_STYLE)),
            new Feature("killeffects", "Килл-эффекты", "Эффекты", "20 эффектов при убийстве", List.of(KILL_EFFECT, SOUND_VOLUME)),
            new Feature("hitsounds", "Звук удара", "Эффекты", "Файл: sectorvisual-sounds/hurt.ogg", List.of(HIT_SOUND_VOLUME)),
            new Feature("deathsounds", "Звук смерти", "Эффекты", "Файл: sectorvisual-sounds/death.ogg", List.of(DEATH_SOUND_VOLUME)),
            new Feature("autorun", "Автобег", "Визуал", "Бег без клавиши спринта", List.of()),
            new Feature("swap", "Круг свапа", "Визуал", "V: круг, G: пара 1 и 2", List.of(SWAP_SIZE)));
}
