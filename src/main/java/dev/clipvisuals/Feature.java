package dev.clipvisuals;

public enum Feature {
    WATERMARK("Водяной знак", true),
    FPS("FPS", true),
    PING("Пинг", true),
    COORDS("Координаты", true),
    DIRECTION("Направление", true),
    SPEED("Скорость", true),
    CLOCK("Часы", true),
    ARMOR("Броня и предмет в руке", true),
    POTIONS("Эффекты зелий", true),
    KEYSTROKES("Нажатые клавиши", true),
    CPS("Клики в секунду", true),
    TARGET_HUD("Target HUD", true),
    CROSSHAIR("Свой прицел", false),
    LOW_HP("Пульс при низком HP", true),
    HURT_FLASH("Вспышка при уроне", true),
    CINEMA_BARS("Киношные полосы", false),
    SMOOTH_CAMERA("Плавная камера", false),
    FULLBRIGHT("Ночное зрение", false),
    TRAIL("След за игроком", false),
    CHINA_HAT("Китайская шляпа", false),
    AURA("Аура вокруг игрока", false),
    JUMP_CIRCLE("Круг при прыжке", true),
    HIT_PARTICLES("Частицы удара", true),
    KILL_EFFECT("Эффект убийства", true),
    RAINBOW("Радужный цвет", true);

    public final String title;
    public final boolean byDefault;

    Feature(String title, boolean byDefault) {
        this.title = title;
        this.byDefault = byDefault;
    }
}
