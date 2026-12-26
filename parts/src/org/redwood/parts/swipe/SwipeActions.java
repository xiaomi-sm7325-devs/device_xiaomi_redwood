/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.redwood.parts.swipe;

import android.content.ContentResolver;
import android.os.UserHandle;
import android.provider.Settings;
import android.view.KeyEvent;

/**
 * What each swipe on the fingerprint sensor does. The settings page writes these and
 * {@link SwipeKeyHandler} reads them in the system server, so they live in secure settings,
 * and this class uses nothing but the framework.
 */
public final class SwipeActions {

    // Values of the action settings, in the order the settings page lists them
    public static final int NOTIFICATIONS = 0;
    public static final int SCROLL = 1;
    public static final int BACK = 2;
    public static final int HOME = 3;
    public static final int RECENT_APPS = 4;
    public static final int SCREENSHOT = 5;
    public static final int FLASHLIGHT = 6;
    public static final int PLAY_PAUSE = 7;
    public static final int NOTHING = 8;

    // The main switch is the system's own, so the framework's notification shade handling
    // follows it too
    public static final String KEY_ENABLED = Settings.Secure.SYSTEM_NAVIGATION_KEYS_ENABLED;

    public static final String KEY_DOWN = "fingerprint_swipe_down_action";
    public static final String KEY_UP = "fingerprint_swipe_up_action";
    public static final String KEY_LEFT = "fingerprint_swipe_left_action";
    public static final String KEY_RIGHT = "fingerprint_swipe_right_action";

    private SwipeActions() {}

    /** The action setting for a swipe key, or null for any other key */
    public static String settingFor(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_DOWN:
                return KEY_DOWN;
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP:
                return KEY_UP;
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT:
                return KEY_LEFT;
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT:
                return KEY_RIGHT;
            default:
                return null;
        }
    }

    /** Down and up open and close the notifications, as without these settings */
    public static int defaultFor(String setting) {
        return KEY_DOWN.equals(setting) || KEY_UP.equals(setting) ? NOTIFICATIONS : NOTHING;
    }

    public static boolean isEnabled(ContentResolver resolver) {
        return Settings.Secure.getIntForUser(resolver, KEY_ENABLED, 0,
                UserHandle.USER_CURRENT) == 1;
    }

    public static boolean setEnabled(ContentResolver resolver, boolean enabled) {
        return Settings.Secure.putIntForUser(resolver, KEY_ENABLED, enabled ? 1 : 0,
                UserHandle.USER_CURRENT);
    }

    public static int get(ContentResolver resolver, String setting) {
        int action = Settings.Secure.getIntForUser(resolver, setting, defaultFor(setting),
                UserHandle.USER_CURRENT);
        return action >= NOTIFICATIONS && action <= NOTHING ? action : defaultFor(setting);
    }

    public static boolean set(ContentResolver resolver, String setting, int action) {
        return Settings.Secure.putIntForUser(resolver, setting, action, UserHandle.USER_CURRENT);
    }
}
