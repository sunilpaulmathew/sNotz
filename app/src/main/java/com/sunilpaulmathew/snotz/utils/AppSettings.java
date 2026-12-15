package com.sunilpaulmathew.snotz.utils;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sunilpaulmathew.snotz.BuildConfig;
import com.sunilpaulmathew.snotz.MainActivity;
import com.sunilpaulmathew.snotz.R;
import com.sunilpaulmathew.snotz.interfaces.EditTextInterface;
import com.sunilpaulmathew.snotz.utils.serializableItems.SettingsEntry;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.Executors;

import in.sunilpaulmathew.sCommon.CommonUtils.sCommonUtils;
import in.sunilpaulmathew.sCommon.Dialog.sSingleChoiceDialog;
import in.sunilpaulmathew.sCommon.Dialog.sSingleItemDialog;
import in.sunilpaulmathew.sCommon.FileUtils.sFileUtils;
import in.sunilpaulmathew.sCommon.ThemeUtils.sThemeUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on October 14, 2021
 */
public class AppSettings {

    public static boolean isAmoledBlackEnabled(Context context) {
        return sThemeUtils.isDarkTheme(context) && sCommonUtils.getBoolean("amoledTheme", false, context);
    }

    private static int getRowPosition(Context context) {
        return sCommonUtils.getInt("span_count", 0, context);
    }

    private static int getFontSizePosition(Context context) {
        for (int i = 0; i < getFontSizes().length; i++) {
            if (sCommonUtils.getInt("font_size", 18, context) == Integer.parseInt(
                    getFontSizes()[i].replace("sp",""))) {
                return i;
            }
        }
        return 0;
    }

    private static int getFontStylePosition(Context context) {
        String style = sCommonUtils.getString("font_style", "bold|italic", context);
        switch (style) {
            case "regular":
                return 0;
            case "italics":
                return 1;
            case "bold":
                return 2;
            default:
                return 3;
        }
    }

    public static int getStyle(Context context) {
        String style = sCommonUtils.getString("font_style", "bold|italic", context);
        switch (style) {
            case "regular":
                return Typeface.NORMAL;
            case "italics":
                return Typeface.ITALIC;
            case "bold":
                return Typeface.BOLD;
            default:
                return Typeface.BOLD_ITALIC;
        }
    }

    public static ArrayList<SettingsEntry> getData(Context context) {
        ArrayList<SettingsEntry> mData = new ArrayList<>();
        mData.add(new SettingsEntry(context.getString(R.string.app_name) + " " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")", context.getString(R.string.copyright, context.getString(R.string.copyright_text)), sCommonUtils.getDrawable(R.drawable.ic_info, context), 1));
        mData.add(new SettingsEntry(context.getString(R.string.app_theme), sThemeUtils.getAppTheme(context), sCommonUtils.getDrawable(R.drawable.ic_theme, context), 2));
        mData.add(new SettingsEntry(context.getString(R.string.app_theme_amoled), context.getString(R.string.app_theme_amoled_description), sCommonUtils.getDrawable(R.drawable.ic_amoled_theme, context), 3));
        mData.add(new SettingsEntry(context.getString(R.string.color_accent), context.getString(R.string.color_accent_summary), sCommonUtils.getDrawable(R.drawable.ic_rgb, context), 4));
        mData.add(new SettingsEntry(context.getString(R.string.security)));
        if (Utils.isFingerprintAvailable(context)) {
            mData.add(new SettingsEntry(context.getString(R.string.biometric_lock), context.getString(R.string.biometric_lock_summary), sCommonUtils.getDrawable(R.drawable.ic_fingerprint, context), 5));
        } else {
            mData.add(new SettingsEntry(context.getString(R.string.pin_protection), context.getString(R.string.pin_protection_message), sCommonUtils.getDrawable(R.drawable.ic_lock, context), 6));
        }
        mData.add(new SettingsEntry(context.getString(R.string.show_hidden_notes), context.getString(R.string.show_hidden_notes_summary), sCommonUtils.getDrawable(R.drawable.ic_eye, context), 7));
        mData.add(new SettingsEntry(context.getString(R.string.customize_note)));
        if (!sNotzColor.isRandomColorScheme(context)) {
            mData.add(new SettingsEntry(context.getString(R.string.note_color_background), context.getString(R.string.color_select_dialog, context.getString(R.string.note_color_background)), sCommonUtils.getDrawable(R.drawable.ic_color, context), 8));
            mData.add(new SettingsEntry(context.getString(R.string.note_color_text), context.getString(R.string.color_select_dialog, context.getString(R.string.note_color_text)), sCommonUtils.getDrawable(R.drawable.ic_text_color, context), 9));
        }
        mData.add(new SettingsEntry(context.getString(R.string.note_color_random), context.getString(R.string.note_color_random_summary), sCommonUtils.getDrawable(R.drawable.ic_colorize, context), 10));
        mData.add(new SettingsEntry(context.getString(R.string.auto_save), context.getString(R.string.auto_save_summary), sCommonUtils.getDrawable(R.drawable.ic_save, context), 11));
        mData.add(new SettingsEntry(context.getString(R.string.check_list_widget_color), context.getString(R.string.check_list_widget_color_summary), sCommonUtils.getDrawable(R.drawable.ic_checklist, context), 12));
        mData.add(new SettingsEntry(context.getString(R.string.notes_in_row), getRows(context), sCommonUtils.getDrawable(R.drawable.ic_row, context), 13));
        mData.add(new SettingsEntry(context.getString(R.string.font_size), context.getString(R.string.font_size_summary, "" + sCommonUtils.getInt("font_size", 18, context)),
                sCommonUtils.getDrawable(R.drawable.ic_format_size, context), 14));
        mData.add(new SettingsEntry(context.getString(R.string.text_style), getFontStyle(context), sCommonUtils.getDrawable(R.drawable.ic_text_style, context), 15));
        mData.add(new SettingsEntry(context.getString(R.string.misc)));
        mData.add(new SettingsEntry(context.getString(R.string.backup_notes_auto), context.getString(R.string.backup_notes_auto_summary), sCommonUtils.getDrawable(R.drawable.ic_backup_auto, context), 16));
        if (!sNotzData.isNotesEmpty(context)) {
            mData.add(new SettingsEntry(context.getString(R.string.backup_notes), context.getString(R.string.backup_notes_summary), sCommonUtils.getDrawable(R.drawable.ic_backup, context), 17));
        }
        mData.add(new SettingsEntry(context.getString(R.string.restore_notes), context.getString(R.string.restore_notes_summary), sCommonUtils.getDrawable(R.drawable.ic_restore, context), 18));
        if (!sNotzData.isNotesEmpty(context)) {
            mData.add(new SettingsEntry(context.getString(R.string.clear_notes), context.getString(R.string.clear_notes_summary), sCommonUtils.getDrawable(R.drawable.ic_clear, context), 19));
        }
        mData.add(new SettingsEntry(context.getString(R.string.invite_friends), context.getString(R.string.invite_friends_Summary), sCommonUtils.getDrawable(R.drawable.ic_share, context), 20));
        mData.add(new SettingsEntry(context.getString(R.string.welcome_note), context.getString(R.string.welcome_note_summary), sCommonUtils.getDrawable(R.drawable.ic_home, context), 21));
        mData.add(new SettingsEntry(context.getString(R.string.translations), context.getString(R.string.translations_summary), sCommonUtils.getDrawable(R.drawable.ic_translate, context), 22));
        mData.add(new SettingsEntry(context.getString(R.string.rate_us), context.getString(R.string.rate_us_Summary), sCommonUtils.getDrawable(R.drawable.ic_rate, context), "https://play.google.com/store/apps/details?id=com.sunilpaulmathew.snotz"));
        mData.add(new SettingsEntry(context.getString(R.string.support), context.getString(R.string.support_summary), sCommonUtils.getDrawable(R.drawable.ic_support, context), "https://t.me/smartpack_kmanager"));
        mData.add(new SettingsEntry(context.getString(R.string.credits), context.getString(R.string.credits_summary), sCommonUtils.getDrawable(R.drawable.ic_credits, context), "https://github.com/sunilpaulmathew/sNotz/blob/master/Credits.md"));
        mData.add(new SettingsEntry(context.getString(R.string.faq), context.getString(R.string.faq_summary), sCommonUtils.getDrawable(R.drawable.ic_faq, context), "https://sunilpaulmathew.github.io/sNotz/faq/"));
        return mData;
    }

    private static String getFontStyle(Context context) {
        String style = sCommonUtils.getString("font_style", "bold|italic", context);
        switch (style) {
            case "regular":
                return context.getString(R.string.text_style_regular);
            case "italics":
                return context.getString(R.string.text_style_italics);
            case "bold":
                return context.getString(R.string.text_style_bold);
            default:
                return context.getString(R.string.text_style_bold_italics);
        }
    }

    private static String getFontStyle(int position) {
        switch (position) {
            case 0:
                return "regular";
            case 1:
                return "italics";
            case 2:
                return "bold";
            default:
                return "bold|italic";
        }
    }

    public static String getRows(Context context) {
        int rows = sCommonUtils.getInt("span_count", 0, context);
        switch (rows) {
            case 1:
                return context.getString(R.string.notes_in_row_summary, "1");
            case 2:
                return context.getString(R.string.notes_in_row_summary, "2");
            case 3:
                return context.getString(R.string.notes_in_row_summary, "3");
            case 4:
                return context.getString(R.string.notes_in_row_summary, "4");
            case 5:
                return context.getString(R.string.notes_in_row_summary, "5");
            default:
                return context.getString(R.string.notes_in_row_default);
        }
    }

    private static String[] getFontSizes() {
        return new String[] {
                "10sp", "11sp", "12sp", "13sp", "14sp", "15sp", "16sp", "17sp", "18sp", "19sp", "20sp",
                "21sp", "22sp", "23sp", "24sp", "25sp"
        };
    }

    public static void backupData(File backupFrom, File backupTo, Context context) {
        if (backupFrom.exists() && !sNotzData.getRawData(context).isEmpty() && backupFrom.length() != backupTo.length()) {
            Executors.newSingleThreadExecutor().execute(() -> sFileUtils.copy(backupFrom, backupTo));
        }
    }

    public static void initializeAppTheme(Activity activity) {
        DynamicColors.applyToActivityIfAvailable(activity);
        int appTheme = sCommonUtils.getInt("appTheme", 0, activity);
        switch (appTheme) {
            case 1:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case 2:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
        activity.getTheme().applyStyle(isAmoledBlackEnabled(activity) ? R.style.AppTheme_Amoled : R.style.AppTheme, true);
    }

    public static void restartApp(Activity activity) {
        Intent mainActivity = new Intent(activity, MainActivity.class);
        mainActivity.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        activity.startActivity(mainActivity);
        activity.finish();
    }

    public static void setRecreateIntent(Intent intent, Activity activity) {
        intent.putExtra("recreate", true);
        activity.setResult(Activity.RESULT_OK, intent);
        activity.finish();
    }

    public static void setReloadIntent(Intent intent, Activity activity) {
        intent.putExtra("reload", true);
        activity.setResult(Activity.RESULT_OK, intent);
        activity.finish();
    }

    public static void setRows(Activity activity) {
        new sSingleChoiceDialog(R.drawable.ic_row, activity.getString(R.string.notes_in_row),
                new String[] {
                        activity.getString(R.string.notes_in_row_default),
                        activity.getString(R.string.notes_in_row_summary, "1"),
                        activity.getString(R.string.notes_in_row_summary, "2"),
                        activity.getString(R.string.notes_in_row_summary, "3"),
                        activity.getString(R.string.notes_in_row_summary, "4"),
                        activity.getString(R.string.notes_in_row_summary, "5")
                }, getRowPosition(activity), activity) {

            @Override
            public void onItemSelected(int itemPosition) {
                sCommonUtils.saveInt("span_count", itemPosition, activity);
                setRecreateIntent(activity.getIntent(), activity);
            }
        }.show();
    }

    public static void setFontSize(Activity activity) {
        new sSingleChoiceDialog(R.drawable.ic_format_size, activity.getString(R.string.font_size),
                getFontSizes(), getFontSizePosition(activity), activity) {

            @Override
            public void onItemSelected(int itemPosition) {
                sCommonUtils.saveInt("font_size", Integer.parseInt(getFontSizes()[itemPosition].replace("sp","")), activity);
                activity.recreate();
                setReloadIntent(activity.getIntent(), activity);
            }
        }.show();
    }

    public static void setFontStyle(Activity activity) {
        new sSingleChoiceDialog(R.drawable.ic_text_style, activity.getString(R.string.text_style),
                new String[] {
                        activity.getString(R.string.text_style_regular),
                        activity.getString(R.string.text_style_italics),
                        activity.getString(R.string.text_style_bold),
                        activity.getString(R.string.text_style_bold_italics)
                }, getFontStylePosition(activity), activity) {

            @Override
            public void onItemSelected(int itemPosition) {
                sCommonUtils.saveString("font_style", getFontStyle(itemPosition), activity);
                activity.recreate();
                setReloadIntent(activity.getIntent(), activity);
            }
        }.show();
    }

    public static void showBackupOptions(Activity activity) {
        new sSingleItemDialog(R.drawable.ic_backup, activity.getString(R.string.backup_notes),
                new String[] {
                        activity.getString(R.string.backup_snotz),
                        activity.getString(R.string.save_text)
                }, activity) {

            @Override
            public void onItemSelected(int itemPosition) {
                if (itemPosition == 0) {
                    saveDialog(Encryption.encrypt(Objects.requireNonNull(sFileUtils.read(new File(activity.getFilesDir(),"snotz")))), activity);
                } else {
                    saveDialog(sNotzUtils.sNotzToText(activity), activity);
                }
            }
        }.show();
    }

    private static void saveDialog(String sNotz, Activity activity) {
        if (Build.VERSION.SDK_INT < 29 && Utils.isPermissionDenied(android.Manifest.permission.WRITE_EXTERNAL_STORAGE, activity)) {
            Utils.requestPermission(new String[] {
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            },activity);
            return;
        }
        new EditTextInterface("sNotz", activity.getString(R.string.backup_notes_hint), activity) {

            @Override
            public void positiveButtonLister(Editable s) {
                if (s != null && !s.toString().trim().isEmpty()) {
                    String fileName = s.toString().trim();
                    if (!fileName.endsWith(".txt")) {
                        fileName += ".txt";
                    }
                    if (fileName.contains(" ")) {
                        fileName = fileName.replace(" ", "_");
                    }
                    if (sFileUtils.exist(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName))) {
                        String finalFileName = fileName;
                        new MaterialAlertDialogBuilder(activity)
                                .setMessage(activity.getString(R.string.backup_notes_warning))
                                .setNegativeButton(activity.getString(R.string.change_name), (dialogInterface, i) -> saveDialog(sNotz, activity))
                                .setPositiveButton(activity.getString(R.string.replace), (dialogInterface, i) -> save(sNotz, finalFileName, activity)).show();
                    } else {
                        save(sNotz, fileName, activity);
                    }
                } else {
                    sCommonUtils.toast(activity.getString(R.string.text_empty), activity).show();
                }
            }
        }.show();
    }

    private static void save(String sNotz, String text, Activity activity) {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, text);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "*/*");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = activity.getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
                OutputStream outputStream = activity.getContentResolver().openOutputStream(Objects.requireNonNull(uri));
                Objects.requireNonNull(outputStream).write(sNotz.getBytes());
                outputStream.close();
            } catch (IOException ignored) {
            }
        } else {
            sFileUtils.create(sNotz, new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), text));
        }
        sCommonUtils.toast(activity.getString(R.string.backup_notes_message, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString() + "/" + text), activity).show();
    }

    public static void setSlideInAnimation(final View viewToAnimate, int position) {
        // Only animate items appearing for the first time
        if (position > -1) {
            viewToAnimate.setTranslationY(50f);
            viewToAnimate.setAlpha(0f);

            viewToAnimate.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(150)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else {
            // Reset properties to ensure recycled views are displayed correctly
            viewToAnimate.setTranslationY(0f);
            viewToAnimate.setAlpha(1f);
        }
    }

}