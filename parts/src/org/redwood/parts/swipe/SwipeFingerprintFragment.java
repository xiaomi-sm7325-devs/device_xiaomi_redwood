/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.redwood.parts.swipe;

import android.content.ContentResolver;
import android.os.Bundle;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragment;
import androidx.preference.SwitchPreference;

import org.lineageos.settings.R;

public class SwipeFingerprintFragment extends PreferenceFragment
        implements Preference.OnPreferenceChangeListener {

    private static final String PREF_ENABLED = "swipe_fingerprint";

    // Each action row and the secure setting it writes
    private static final String[][] ACTION_PREFS = {
        {"swipe_fingerprint_down", SwipeActions.KEY_DOWN},
        {"swipe_fingerprint_up", SwipeActions.KEY_UP},
        {"swipe_fingerprint_left", SwipeActions.KEY_LEFT},
        {"swipe_fingerprint_right", SwipeActions.KEY_RIGHT},
    };

    private ContentResolver mResolver;
    private SwitchPreference mToggle;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.swipe_fingerprint_settings);
        mResolver = getContext().getContentResolver();

        mToggle = findPreference(PREF_ENABLED);
        mToggle.setOnPreferenceChangeListener(this);

        for (String[] pref : ACTION_PREFS) {
            ListPreference list = findPreference(pref[0]);
            list.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // The main switch is the system's own setting, so it can change elsewhere too
        mToggle.setChecked(SwipeActions.isEnabled(mResolver));
        for (String[] pref : ACTION_PREFS) {
            ListPreference list = findPreference(pref[0]);
            list.setValue(String.valueOf(SwipeActions.get(mResolver, pref[1])));
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (preference == mToggle) {
            return SwipeActions.setEnabled(mResolver, (Boolean) newValue);
        }
        for (String[] pref : ACTION_PREFS) {
            if (pref[0].equals(preference.getKey())) {
                return SwipeActions.set(mResolver, pref[1],
                        Integer.parseInt((String) newValue));
            }
        }
        return false;
    }
}
