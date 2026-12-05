package dev.flexy.dynamicisland;

public final class Settings {
    public static final String FILE = "settings";
    public static final android.net.Uri URI = android.net.Uri.parse("content://dev.flexy.dynamicisland.settings");
    public static final String METHOD_GET = "get";

    public static final String MAX_CHARS = "max_chars";
    public static final int MIN_MAX_CHARS = 4;
    public static final int MAX_MAX_CHARS = 20;
    public static final int NO_MAX_CHARS = MAX_MAX_CHARS + 1;
    public static final int DEF_MAX_CHARS = NO_MAX_CHARS;

    public static final String PREVIEW_LENGTH = "preview_length";

    public static final String ALERT_PODS = "alert_pods";
    public static final String PODS_EVERY_UNLOCK = "pods_every_unlock";
    public static final String ALERT_DND = "alert_dnd";
    public static final String ALERT_RINGER = "alert_ringer";

    public static final String ALERT_BATTERY = "alert_battery";
    public static final boolean DEF_ALERT_BATTERY = true;

    public static final String ALERT_HOTSPOT = "alert_hotspot";
    public static final boolean DEF_ALERT_HOTSPOT = true;
    public static final String ALERT_UNLOCK = "alert_unlock";
    public static final boolean DEF_ALERT_UNLOCK = true;
    public static final String ALERT_RIDE = "alert_ride";
    public static final boolean DEF_ALERT_RIDE = true;
    public static final String ALERT_DOWNLOAD = "alert_download";
    public static final boolean DEF_ALERT_DOWNLOAD = true;
    public static final String PRIORITY_ORDER = "priority_order";
    public static final String DEF_PRIORITY_ORDER = "CALL,NAVIGATION,RECORDING,TIMER,LIVE,MEDIA,CHARGING";
    public static final String LYRICS = "lyrics";
    public static final boolean DEF_LYRICS = true;
    public static final String CHARGE_WATTS = "charge_watts";
    public static final boolean DEF_CHARGE_WATTS = true;
    public static final String NOW_BAR_MIRROR = "now_bar_mirror";
    public static final boolean DEF_NOW_BAR_MIRROR = true;
    public static final String LOCK_SCREEN_ITEMS = "lock_screen_items";
    public static final boolean DEF_LOCK_SCREEN_ITEMS = true;
    public static final String BRACKETS = "brackets";
    public static final boolean DEF_BRACKETS = true;
    public static final String OUTLINE = "outline";
    public static final boolean DEF_OUTLINE = true;
    public static final String OUTLINE_TINT = "outline_tint";
    public static final boolean DEF_OUTLINE_TINT = true;
    public static final String WAVY_SEEK = "wavy_seek";
    public static final boolean DEF_WAVY_SEEK = true;
    public static final String ALERT_AIRPLANE = "alert_airplane";
    public static final boolean DEF_ALERT_AIRPLANE = true;
    public static final String ALERT_CLIPBOARD = "alert_clipboard";
    public static final boolean DEF_ALERT_CLIPBOARD = false;
    public static final String WIDGET_NET = "widget_net";
    public static final boolean DEF_WIDGET_NET = false;
    public static final String WIDGET_RAM = "widget_ram";
    public static final boolean DEF_WIDGET_RAM = false;
    public static final String WIDGET_ALARM = "widget_alarm";
    public static final boolean DEF_WIDGET_ALARM = false;
    public static final String VISUALIZER_REAL = "visualizer_real";
    public static final boolean DEF_VISUALIZER_REAL = true;
    public static final String BRACKET_CURVE = "bracket_curve";
    public static final boolean DEF_BRACKET_CURVE = true;
    public static final String BRACKET_SHOOT = "bracket_shoot";
    public static final boolean DEF_BRACKET_SHOOT = true;
    public static final String HAPTICS = "haptics";
    public static final boolean DEF_HAPTICS = true;
    public static final String SPIN_ART = "spin_art";
    public static final boolean DEF_SPIN_ART = false;
    public static final String HIDE_PAUSED_MEDIA = "hide_paused_media";
    public static final boolean DEF_HIDE_PAUSED_MEDIA = false;
    public static final String PERSISTENT_CHARGING = "persistent_charging";
    public static final boolean DEF_PERSISTENT_CHARGING = false;
    public static final String HIDE_LANDSCAPE = "hide_landscape";
    public static final boolean DEF_HIDE_LANDSCAPE = false;
    public static final String WIDGET_TEMP = "widget_temp";
    public static final boolean DEF_WIDGET_TEMP = false;
    public static final String ALERT_POWER_SAVING = "alert_power_saving";
    public static final boolean DEF_ALERT_POWER_SAVING = true;
    public static final String ALERT_NOTIFICATIONS = "alert_notifications";
    public static final boolean DEF_ALERT_NOTIFICATIONS = false;
    /** "restart:<millis>" albo "crash:<millis>" z przycisków w ustawieniach; czyta to IslandController w SystemUI. */
    public static final String RESTART_TOKEN = "restart_token";
    public static final String ALERT_NFC_PAY = "alert_nfc_pay";
    public static final boolean DEF_ALERT_NFC_PAY = true;
    public static final String ALERT_OTP = "alert_otp";
    public static final boolean DEF_ALERT_OTP = true;
    public static final String ALERT_PRIVACY = "alert_privacy";
    public static final boolean DEF_ALERT_PRIVACY = true;
    public static final String PRIVACY_LOCATION = "privacy_location";
    public static final boolean DEF_PRIVACY_LOCATION = false;

    public static final boolean DEF_ALERT_PODS = true;
    public static final boolean DEF_PODS_EVERY_UNLOCK = true;
    public static final boolean DEF_ALERT_DND = true;
    public static final boolean DEF_ALERT_RINGER = true;

    public static final String POSITION = "island_position";
    public static final int POS_CENTER = 0;
    public static final int POS_LEFT = 1;
    public static final int POS_CAMERA = 2;
    public static final int DEF_POSITION = POS_CENTER;

    public static final String POSITION_PHONE = "island_position_phone";
    public static final String GLASS_PILL = "glass_pill";
    public static final String GLASS_PILL_PHONE = "glass_pill_phone";
    public static final boolean DEF_GLASS_PILL = false;

    public static final String DETAILED_BUBBLE = "detailed_bubble";
    public static final boolean DEF_DETAILED_BUBBLE = false;
    public static final String FROSTED_CARDS = "frosted_cards";
    public static final boolean DEF_FROSTED_CARDS = false;
    public static final String SPOTIFY_RECENTS = "spotify_recents";
    public static final boolean DEF_SPOTIFY_RECENTS = false;

    private Settings() {
    }
}
