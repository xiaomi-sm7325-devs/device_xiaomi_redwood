/*
 * Copyright (C) 2027 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.settings.dirac;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/** Dolby's own on/off switch, as daxService's content provider offers it. */
final class DolbySwitch {
    private static final String TAG = "MiSoundDolby";

    enum State { ON, OFF, UNKNOWN }

    private static final Uri BASE = Uri.parse("content://com.dolby.daxservice.dolbyprovider/3");
    private static final Uri STATUS = Uri.withAppendedPath(BASE, "status");
    private static final Uri ACTIVE = Uri.withAppendedPath(BASE, "active");

    private final ContentResolver resolver;

    DolbySwitch(Context context) {
        resolver = context.getContentResolver();
    }

    /**
     * UNKNOWN when Dolby is missing or its effect can't be reached. The provider reports that as
     * no row, or as off with profile -1, so don't take the latter for off.
     */
    State state() {
        try (Cursor c = resolver.query(STATUS, null, null, null, null)) {
            if (c == null || !c.moveToFirst()) return State.UNKNOWN;
            int profile = c.getColumnIndex("dolby_profile");
            if (profile < 0 || c.getInt(profile) < 0) return State.UNKNOWN;
            return "1".equals(c.getString(c.getColumnIndexOrThrow("dolby_status")))
                    ? State.ON : State.OFF;
        } catch (RuntimeException e) {
            Log.w(TAG, "Unable to read the Dolby state", e);
            return State.UNKNOWN;
        }
    }

    /** True only once Dolby reports the requested state. */
    boolean set(boolean on) {
        try {
            resolver.update(Uri.withAppendedPath(ACTIVE, on ? "1" : "0"), new ContentValues(),
                    null, null);
        } catch (RuntimeException e) {
            Log.w(TAG, "Unable to turn Dolby " + (on ? "on" : "off"), e);
            return false;
        }
        return state() == (on ? State.ON : State.OFF);
    }

    boolean observe(ContentObserver observer) {
        try {
            resolver.registerContentObserver(ACTIVE, true, observer);
            return true;
        } catch (RuntimeException e) {
            Log.w(TAG, "Unable to watch the Dolby state", e);
            return false;
        }
    }

    void stopObserving(ContentObserver observer) {
        resolver.unregisterContentObserver(observer);
    }
}
