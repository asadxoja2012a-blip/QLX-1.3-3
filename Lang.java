package dev.qlx;

import java.util.HashMap;
import java.util.Map;

/** English -> Russian. Keys are the English texts used in the UI. */
public final class Lang {
    private static final Map<String, String> RU = new HashMap<>();

    static {
        String[][] p = {
                {"VISUALS & COSMETICS", "ВИЗУАЛ И КОСМЕТИКА"}, {"client-side", "клиентский мод"},
                {"THEME", "ТЕМА"}, {"Active: ", "Активна: "},
                {"Player", "Игрок"}, {"World", "Мир"}, {"HUD", "Интерфейс"}, {"Combat", "Бой"},
                {"Left click: next   |   Right click: previous", "ЛКМ: далее   |   ПКМ: назад"},
                {"Hat", "Шляпа"}, {"Hat on others", "Шляпа у других"}, {"Wings", "Крылья"},
                {"Glow eyes", "Глаза"}, {"Particles", "Частицы"}, {"Shape", "Форма"},
                {"Hand swing", "Удар рукой"}, {"Eating", "Еда"},
                {"Block outline", "Контур блока"}, {"Color hitbox", "Цвет хитбокса"},
                {"Themed sky", "Небо в цвет"}, {"Low fire", "Огонь снизу"}, {"Proj. trail", "След снарядов"},
                {"Ground items", "Предметы"}, {"Inventory skin", "Скин инвентаря"},
                {"Crosshair", "Прицел"}, {"Hotbar", "Хотбар"}, {"Watermark", "Ватермарк"}, {"Language", "Язык"},
                {"Target ring", "Кольцо цели"}, {"Target card", "Карточка цели"},
                {"Hit sounds", "Звуки ударов"}, {"Kill effect", "Эффект убийства"}, {"Crit particles", "Крит-частицы"},
                // values
                {"Off", "Выкл"}, {"Static", "Статика"}, {"Float", "Парение"}, {"Spin", "Вращение"},
                {"Orbit", "Орбита"}, {"Me", "Я"}, {"All", "Все"}, {"Aura", "Аура"}, {"Trail", "След"},
                {"Star", "Звезда"}, {"Diamond", "Ромб"}, {"Glow", "Свет"}, {"Mix", "Микс"},
                {"Vanilla", "Обычный"}, {"Slash", "Рубящий"}, {"Smooth", "Плавный"},
                {"Chomp", "Укус"}, {"Wobble", "Качание"}, {"Lying", "Лежат"}, {"Levitate", "Левитация"},
                {"Circle", "Круг"}, {"Helix", "Спираль"}, {"Halo", "Нимб"}, {"Full", "Полная"},
                {"Night vision", "Ночное зрение"}, {"Move HUD", "Двигать HUD"},
                {"Drag elements with the mouse   |   R - reset   |   ESC - save",
                        "Тяни элементы мышкой   |   R - сброс   |   ESC - сохранить"},
                {"Mouse wheel: change values", "Колёсико: менять значения"},
                {"Target", "Цель"},
                {"Zoom", "Зум"}, {"Info panel", "Инфо-панель"}, {"Armor HUD", "Броня"}, {"Preset", "Пресет"},
                {"Minimal", "Минимум"}, {"Balanced", "Баланс"}, {"Ultra", "Ультра"},
                {"Info", "Инфо"}, {"Armor", "Броня"}, {"Facing", "Курс"}, {"Ping", "Пинг"},
                {"north", "Север"}, {"south", "Юг"}, {"west", "Запад"}, {"east", "Восток"},
                {"On", "Вкл"}
        };
        for (String[] e : p) RU.put(e[0], e[1]);
    }

    private Lang() {}

    public static String t(String en) {
        if (Config.lang == 1) {
            String r = RU.get(en);
            if (r != null) return r;
        }
        return en;
    }
}
