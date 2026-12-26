/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.redwood.parts.swipe;

import android.app.StatusBarManager;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Point;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.display.DisplayManager;
import android.hardware.input.InputManager;
import android.hardware.input.InputManagerGlobal;
import android.media.AudioManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.Display;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowManager;

import com.android.internal.os.DeviceKeyHandler;
import com.android.internal.util.ScreenshotHelper;

/**
 * Runs the swipe fingerprint actions. The framework loads it into the system server from
 * config_deviceKeyHandlerLibs and hands it every key first; swipes on the sensor arrive as the
 * SYSTEM_NAVIGATION keys (see uinput_nav.kl). It may use nothing but the framework.
 */
public class SwipeKeyHandler implements DeviceKeyHandler {

    private static final String TAG = "SwipeFingerprint";

    // The scroll action drags across the middle of the screen like a finger would: this far,
    // as a fraction of the screen, over this long, in this many steps
    private static final float SCROLL_DISTANCE_FRACTION = 0.3f;
    private static final long SCROLL_DURATION_MS = 120;
    private static final int SCROLL_STEPS = 8;

    private final Context mContext;
    private final ContentResolver mResolver;
    private final Handler mHandler;
    private final PowerManager mPowerManager;
    private final CameraManager mCameraManager;

    private String mTorchCameraId;
    private boolean mTorchOn;

    public SwipeKeyHandler(Context context) {
        mContext = context;
        mResolver = context.getContentResolver();
        mPowerManager = context.getSystemService(PowerManager.class);
        mCameraManager = context.getSystemService(CameraManager.class);

        // Off the input thread: actions inject events and talk to other services
        HandlerThread thread = new HandlerThread(TAG);
        thread.start();
        mHandler = new Handler(thread.getLooper());
    }

    @Override
    public KeyEvent handleKeyEvent(KeyEvent event) {
        final int keyCode = event.getKeyCode();
        final String setting = SwipeActions.settingFor(keyCode);
        if (setting == null || !SwipeActions.isEnabled(mResolver)) {
            return event;
        }

        final int action = SwipeActions.get(mResolver, setting);
        if (action == SwipeActions.NOTIFICATIONS
                && (keyCode == KeyEvent.KEYCODE_SYSTEM_NAVIGATION_DOWN
                        || keyCode == KeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP)) {
            // The framework opens and closes the shade on these keys itself
            return event;
        }

        if (event.getAction() == KeyEvent.ACTION_UP && !event.isCanceled()
                && mPowerManager.isInteractive()) {
            mHandler.post(() -> run(action, keyCode));
        }
        return null;
    }

    private void run(int action, int keyCode) {
        switch (action) {
            case SwipeActions.NOTIFICATIONS:
                mContext.getSystemService(StatusBarManager.class).togglePanel();
                break;
            case SwipeActions.SCROLL:
                scroll(keyCode);
                break;
            case SwipeActions.BACK:
                injectKey(KeyEvent.KEYCODE_BACK);
                break;
            case SwipeActions.HOME:
                injectKey(KeyEvent.KEYCODE_HOME);
                break;
            case SwipeActions.RECENT_APPS:
                injectKey(KeyEvent.KEYCODE_APP_SWITCH);
                break;
            case SwipeActions.SCREENSHOT:
                new ScreenshotHelper(mContext).takeScreenshot(
                        WindowManager.ScreenshotSource.SCREENSHOT_KEY_OTHER, mHandler, null);
                break;
            case SwipeActions.FLASHLIGHT:
                toggleTorch();
                break;
            case SwipeActions.PLAY_PAUSE:
                dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                break;
            case SwipeActions.NOTHING:
            default:
                break;
        }
    }

    private void injectKey(int keyCode) {
        final long now = SystemClock.uptimeMillis();
        injectKey(now, now, KeyEvent.ACTION_DOWN, keyCode);
        injectKey(now, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode);
    }

    private void injectKey(long downTime, long eventTime, int action, int keyCode) {
        final KeyEvent key = new KeyEvent(downTime, eventTime, action, keyCode, 0 /* repeat */,
                0 /* metaState */, KeyCharacterMap.VIRTUAL_KEYBOARD, 0 /* scancode */,
                KeyEvent.FLAG_FROM_SYSTEM, InputDevice.SOURCE_KEYBOARD);
        InputManagerGlobal.getInstance().injectInputEvent(key,
                InputManager.INJECT_INPUT_EVENT_MODE_ASYNC);
    }

    private void dispatchMediaKey(int keyCode) {
        final AudioManager audioManager = mContext.getSystemService(AudioManager.class);
        final long now = SystemClock.uptimeMillis();
        audioManager.dispatchMediaKeyEvent(
                new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
        audioManager.dispatchMediaKeyEvent(
                new KeyEvent(now, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode, 0));
    }

    /** Drags the screen the way the finger moved on the sensor */
    private void scroll(int keyCode) {
        final Display display = mContext.getSystemService(DisplayManager.class)
                .getDisplay(Display.DEFAULT_DISPLAY);
        final Point size = new Point();
        display.getRealSize(size);

        float dx = 0, dy = 0;
        switch (keyCode) {
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_DOWN:
                dy = size.y * SCROLL_DISTANCE_FRACTION;
                break;
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP:
                dy = -size.y * SCROLL_DISTANCE_FRACTION;
                break;
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT:
                dx = -size.x * SCROLL_DISTANCE_FRACTION;
                break;
            case KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT:
                dx = size.x * SCROLL_DISTANCE_FRACTION;
                break;
        }
        final float startX = size.x / 2f - dx / 2;
        final float startY = size.y / 2f - dy / 2;

        final long downTime = SystemClock.uptimeMillis();
        injectTouch(downTime, downTime, MotionEvent.ACTION_DOWN, startX, startY);
        for (int i = 1; i <= SCROLL_STEPS; i++) {
            final float progress = (float) i / SCROLL_STEPS;
            final long time = downTime + SCROLL_DURATION_MS * i / SCROLL_STEPS;
            SystemClock.sleep(SCROLL_DURATION_MS / SCROLL_STEPS);
            injectTouch(downTime, time, i == SCROLL_STEPS ? MotionEvent.ACTION_UP
                    : MotionEvent.ACTION_MOVE, startX + dx * progress, startY + dy * progress);
        }
    }

    private void injectTouch(long downTime, long eventTime, int action, float x, float y) {
        final MotionEvent event = MotionEvent.obtain(downTime, eventTime, action, x, y, 0);
        event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        InputManagerGlobal.getInstance().injectInputEvent(event,
                InputManager.INJECT_INPUT_EVENT_MODE_ASYNC);
        event.recycle();
    }

    private void toggleTorch() {
        try {
            if (mTorchCameraId == null) {
                mTorchCameraId = findTorchCamera();
                if (mTorchCameraId == null) {
                    Log.w(TAG, "No camera with a flash");
                    return;
                }
                // Not at boot, when the camera service may not be up yet. Other apps turn the
                // flashlight on and off too, so follow it from here on.
                mCameraManager.registerTorchCallback(new CameraManager.TorchCallback() {
                    @Override
                    public void onTorchModeChanged(String cameraId, boolean enabled) {
                        if (cameraId.equals(mTorchCameraId)) {
                            mTorchOn = enabled;
                        }
                    }
                }, mHandler);
            }
            mCameraManager.setTorchMode(mTorchCameraId, !mTorchOn);
        } catch (CameraAccessException | IllegalArgumentException e) {
            Log.w(TAG, "Couldn't switch the flashlight", e);
        }
    }

    private String findTorchCamera() throws CameraAccessException {
        for (String id : mCameraManager.getCameraIdList()) {
            final CameraCharacteristics c = mCameraManager.getCameraCharacteristics(id);
            final Boolean flash = c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
            final Integer facing = c.get(CameraCharacteristics.LENS_FACING);
            if (Boolean.TRUE.equals(flash) && facing != null
                    && facing == CameraCharacteristics.LENS_FACING_BACK) {
                return id;
            }
        }
        return null;
    }
}
