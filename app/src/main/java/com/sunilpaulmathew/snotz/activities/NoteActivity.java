package com.sunilpaulmathew.snotz.activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textview.MaterialTextView;
import com.google.gson.JsonObject;
import com.sunilpaulmathew.snotz.R;
import com.sunilpaulmathew.snotz.adapters.CheckListAdapter;
import com.sunilpaulmathew.snotz.utils.AppSettings;
import com.sunilpaulmathew.snotz.utils.CheckLists;
import com.sunilpaulmathew.snotz.utils.Utils;
import com.sunilpaulmathew.snotz.utils.dialogs.ProgressDialog;
import com.sunilpaulmathew.snotz.utils.sNotzColor;
import com.sunilpaulmathew.snotz.utils.sNotzData;
import com.sunilpaulmathew.snotz.utils.sNotzUtils;
import com.sunilpaulmathew.snotz.utils.sNotzWidgets;
import com.sunilpaulmathew.snotz.utils.serializableItems.CheckListsEntry;
import com.sunilpaulmathew.snotz.utils.serializableItems.sNotzEntry;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import in.sunilpaulmathew.colorpicker.ColorPickerDialog;
import in.sunilpaulmathew.sCommon.CommonUtils.sCommonUtils;
import in.sunilpaulmathew.sCommon.CommonUtils.sExecutor;
import in.sunilpaulmathew.sCommon.FileUtils.sFileUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on October 13, 2020
 */
public class NoteActivity extends BaseActivity {

    private AppCompatEditText mContents;
    private AppCompatImageButton mChecklist, mSave;
    private AppCompatImageButton mReadingMode;
    private LinearLayoutCompat mColorLayout;
    private MaterialCardView mColorBackground, mColorText;
    private NestedScrollView mScrollView;
    private RecyclerView mRecyclerView;
    private SwitchMaterial mHidden;

    private boolean isChecklist = false, isNoteModified = false;
    private boolean isSaving = false, hasSavedChanges = false;
    private String lastSavedAction = null;

    private int mSelectedColorBg, mSelectedColorTxt;
    private int mSavedColorBg, mSavedColorTxt;
    private boolean mSavedHidden;
    private long mSavedDate;

    private final List<CheckListsEntry> mData = new ArrayList<>();

    public static final String COLOR_BG_INTENT = "bg_color";
    public static final String COLOR_TXT_INTENT = "txt_color";
    public static final String HIDDEN_INTENT = "hidden";
    public static final String NOTE_INTENT = "note";
    public static final String NOTE_ID_INTENT = "note_id";

    private int mNoteID;
    private String mNote = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note, R.id.layout_main);

        mChecklist = findViewById(R.id.checklist);
        AppCompatImageButton mAZ = findViewById(R.id.az_button);
        mSave = findViewById(R.id.save_button);
        mReadingMode = findViewById(R.id.reading_mode);
        mContents = findViewById(R.id.contents);
        mColorLayout = findViewById(R.id.color_layout);
        mColorBackground = findViewById(R.id.color_background);
        mColorText = findViewById(R.id.color_text);
        mScrollView = findViewById(R.id.scroll_view);
        MaterialTextView mTitle = findViewById(R.id.title);
        mRecyclerView = findViewById(R.id.recycler_view);
        mHidden = findViewById(R.id.hidden);

        int mColorBG = getIntent().getIntExtra(COLOR_BG_INTENT, Integer.MIN_VALUE);
        int mColorTxt = getIntent().getIntExtra(COLOR_TXT_INTENT, Integer.MIN_VALUE);
        boolean mHiddenNote = getIntent().getBooleanExtra(HIDDEN_INTENT, false);
        mNoteID = getIntent().getIntExtra(NOTE_ID_INTENT, -1);
        mNote = getIntent().getStringExtra(NOTE_INTENT);

        isChecklist = CheckLists.isValidCheckList(mNote);

        mHidden.setThumbTintList(ColorStateList.valueOf(sNotzColor.getAppAccentColor(this)));
        mAZ.setColorFilter(sNotzColor.getAppAccentColor(this));
        mChecklist.setColorFilter(sNotzColor.getAppAccentColor(this));
        mSave.setColorFilter(sNotzColor.getAppAccentColor(this));
        mTitle.setTextColor(sNotzColor.getAppAccentColor(this));

        mHidden.setChecked(mHiddenNote);
        mSavedHidden = mHiddenNote;

        if (mNoteID == -1 && mNote == null) {
            mChecklist.setVisibility(View.VISIBLE);
        } else {
            mChecklist.setVisibility(View.GONE);
        }

        if (mColorBG != Integer.MIN_VALUE) {
            mSelectedColorBg = mColorBG;
        } else {
            mSelectedColorBg = sNotzColor.getAccentColor(this);
        }
        mSavedColorBg = mSelectedColorBg;
        mColorBackground.setCardBackgroundColor(mSelectedColorBg);
        mScrollView.setBackgroundColor(mSelectedColorBg);

        if (mColorTxt != Integer.MIN_VALUE) {
            mSelectedColorTxt = mColorTxt;
        } else {
            mSelectedColorTxt = sNotzColor.getTextColor(this);
        }
        mSavedColorTxt = mSelectedColorTxt;
        mColorText.setCardBackgroundColor(mSelectedColorTxt);
        mContents.setTextColor(mSelectedColorTxt);
        mContents.setHintTextColor(mSelectedColorTxt);

        mContents.setTextSize(TypedValue.COMPLEX_UNIT_SP, sCommonUtils.getInt("font_size", 18, this));
        mContents.setTypeface(null, AppSettings.getStyle(this));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            mContents.setTextCursorDrawable(sNotzUtils.getColoredDrawable(mContents.getCurrentTextColor(), R.drawable.ic_cursor, this));
        }

        if (!isChecklist) {
            Utils.toggleKeyboard(mContents, this);
        }

        if (mNote != null) {
            if (mNoteID == -1) {
                isNoteModified = true;
            }
            mContents.setText(mNote);
        }

        if (mNote == null || isChecklist) {
            mReadingMode.setVisibility(View.GONE);
        }

        updateSaveButtonState();

        mColorLayout.setVisibility(isChecklist ? View.GONE : View.VISIBLE);
        mScrollView.setVisibility(isChecklist ? View.GONE : View.VISIBLE);
        mContents.setVisibility(isChecklist ? View.GONE : View.VISIBLE);
        mRecyclerView.setVisibility(!isChecklist ? View.GONE : View.VISIBLE);
        mAZ.setVisibility(!isChecklist ? View.GONE : View.VISIBLE);

        mRecyclerView.setLayoutManager(new GridLayoutManager(this, Utils.getSpanCount(this)));
        mRecyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        if (CheckLists.isValidCheckList(mNote)) {
            try {
                for (int i = 0; i < Objects.requireNonNull(CheckLists.getChecklists(mNote)).size(); i++) {
                    JsonObject object = Objects.requireNonNull(CheckLists.getChecklists(mNote)).get(i).getAsJsonObject();
                    String title = object.get("title").getAsString();
                    if (title != null && !title.trim().isEmpty()) {
                        mData.add(new CheckListsEntry(title, object.get("done").getAsBoolean(), false));
                    }
                }
            } catch (NullPointerException ignored) {
            }
        }

        mRecyclerView.setAdapter(new CheckListAdapter(mData));

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                return makeMovementFlags(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                if (viewHolder.getBindingAdapterPosition() < target.getBindingAdapterPosition()) {
                    for (int i = viewHolder.getBindingAdapterPosition(); i < target.getBindingAdapterPosition(); i++) {
                        Collections.swap(mData, i, i + 1);
                    }
                } else {
                    for (int i = viewHolder.getBindingAdapterPosition(); i > target.getBindingAdapterPosition(); i--) {
                        Collections.swap(mData, i, i - 1);
                    }
                }
                Objects.requireNonNull(recyclerView.getAdapter()).notifyItemMoved(viewHolder.getBindingAdapterPosition(), target.getBindingAdapterPosition());
                onContentOrStyleModified();
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
            }
        });

        itemTouchHelper.attachToRecyclerView(mRecyclerView);

        mChecklist.setOnClickListener(v -> {
            if (isChecklist) {
                mContents.setVisibility(View.VISIBLE);
                mScrollView.setVisibility(View.VISIBLE);
                mColorLayout.setVisibility(View.VISIBLE);
                mChecklist.setImageDrawable(sCommonUtils.getDrawable(R.drawable.ic_checklist, this));
                Utils.toggleKeyboard(mContents, this);
                mRecyclerView.setVisibility(View.GONE);
                mAZ.setVisibility(View.GONE);
                isChecklist = false;
                isNoteModified = false;
                mData.clear();
            } else {
                mContents.setText(null);
                mContents.setVisibility(View.GONE);
                mColorLayout.setVisibility(View.GONE);
                mRecyclerView.setVisibility(View.VISIBLE);
                mData.clear();
                mData.add(new CheckListsEntry("", false, false));
                mChecklist.setImageDrawable(sCommonUtils.getDrawable(R.drawable.ic_note, this));
                mScrollView.setVisibility(View.GONE);
                mAZ.setVisibility(View.VISIBLE);
                hideKeyBoard();
                isNoteModified = false;
                isChecklist = true;
            }
            updateSaveButtonState();
        });

        mColorBackground.setOnClickListener(v -> ColorPickerDialog
                .with(this)
                .setTitle(R.string.choose_color)
                .initialColor(mSelectedColorBg)
                .density(12)
                .setOnColorSelectedListener(selectedColor -> {
                })
                .setPositiveButton(R.string.ok, (dialog, selectedColor, allColors) -> {
                    mScrollView.setBackgroundColor(selectedColor);
                    mColorBackground.setCardBackgroundColor(selectedColor);
                    mSelectedColorBg = selectedColor;
                    onContentOrStyleModified();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                }).build().show()
        );

        mColorText.setOnClickListener(v -> ColorPickerDialog
                .with(this)
                .setTitle(R.string.choose_color)
                .initialColor(mSelectedColorTxt)
                .density(12)
                .setOnColorSelectedListener(selectedColor -> {
                })
                .setPositiveButton(R.string.ok, (dialog, selectedColor, allColors) -> {
                    mContents.setTextColor(selectedColor);
                    mContents.setHintTextColor(selectedColor);
                    mColorText.setCardBackgroundColor(selectedColor);
                    mSelectedColorTxt = selectedColor;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        mContents.setTextCursorDrawable(sNotzUtils.getColoredDrawable(selectedColor, R.drawable.ic_cursor, this));
                    }
                    onContentOrStyleModified();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> {
                }).build().show()
        );

        mReadingMode.setOnClickListener(v -> {
            if (sCommonUtils.getBoolean("readmode_warning_hide", false, this)) {
                launchReadingMode();
            } else {
                View checkBoxView = View.inflate(this, R.layout.layout_checkbox, null);
                MaterialCheckBox checkBox = checkBoxView.findViewById(R.id.checkbox);
                checkBox.setChecked(false);
                checkBox.setText(getString(R.string.hide));

                new MaterialAlertDialogBuilder(this)
                        .setCancelable(false)
                        .setView(checkBoxView)
                        .setTitle(R.string.app_name)
                        .setIcon(R.mipmap.ic_launcher)
                        .setMessage(getString(R.string.reading_mode_message) + (isNoteModified ? "\n\n" + getString(
                                R.string.reading_mode_warning) : ""))
                        .setNeutralButton(R.string.cancel, (dialogInterface, i) -> {
                        })
                        .setPositiveButton(R.string.go_ahead, (dialogInterface, i) -> {
                            sCommonUtils.saveBoolean("readmode_warning_hide", checkBox.isChecked(), this);
                            launchReadingMode();
                        }).show();
            }
        });

        mHidden.setOnClickListener(v -> onContentOrStyleModified());

        mContents.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                onContentOrStyleModified();
            }
        });

        mAZ.setOnClickListener(v -> {
            if (mData.size() > 1) {
                mData.sort((lhs, rhs) -> String.CASE_INSENSITIVE_ORDER.compare(lhs.getTitle(), rhs.getTitle()));
                mRecyclerView.setAdapter(new CheckListAdapter(mData));
                onContentOrStyleModified();
            }
        });

        mSave.setOnClickListener(v -> {
            if (!hasValidContent()) {
                sCommonUtils.toast(getString(R.string.text_empty), this).show();
                return;
            }
            if (mNoteID != -1 && !hasUnsavedChanges()) {
                return;
            }
            saveNote(false);
        });

        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!isSaving) {
                    exit().execute();
                }
            }
        });
    }

    private List<CheckListsEntry> getValidChecklistItems() {
        List<CheckListsEntry> validItems = new ArrayList<>();
        for (CheckListsEntry item : mData) {
            if (item.getTitle() != null && !item.getTitle().trim().isEmpty()) {
                validItems.add(item);
            }
        }
        return validItems;
    }

    private boolean hasValidContent() {
        if (isChecklist) {
            return !getValidChecklistItems().isEmpty();
        }
        return mContents.getText() != null && !mContents.getText().toString().trim().isEmpty();
    }

    private boolean hasUnsavedChanges() {
        if (isChecklist) {
            String currentChecklist = CheckLists.getChecklistString(getValidChecklistItems());
            return mNoteID == -1
                    ? !currentChecklist.isEmpty()
                    : !currentChecklist.equals(mNote) || mHidden.isChecked() != mSavedHidden;
        }
        String currentText = mContents.getText() != null ? mContents.getText().toString().trim() : "";
        return mNoteID == -1
                ? !currentText.isEmpty()
                : !currentText.equals(mNote)
                || mSelectedColorBg != mSavedColorBg
                || mSelectedColorTxt != mSavedColorTxt
                || mHidden.isChecked() != mSavedHidden;
    }

    private void onContentOrStyleModified() {
        isNoteModified = true;
        updateSaveButtonState();
    }

    private void launchReadingMode() {
        if (hasSavedChanges) {
            setResult(Activity.RESULT_OK, buildResultIntent());
        }
        Intent readOnlyMode = new Intent(this, ReadNoteActivity.class);
        readOnlyMode.putExtra(ReadNoteActivity.NOTE_INTENT, mNote);
        startActivity(readOnlyMode);
        finish();
    }

    private void hideKeyBoard() {
        if (mContents != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(mContents.getWindowToken(), 0);
            }
        }
    }

    private void deleteNote() {
        if (isSaving) return;

        new sExecutor() {
            private final Activity activity = NoteActivity.this;
            private List<sNotzEntry> data;
            private ProgressDialog progressDialog;

            @Override
            public void onPreExecute() {
                progressDialog = new ProgressDialog(activity);
                progressDialog.setIcon(R.mipmap.ic_launcher);
                progressDialog.setTitle(R.string.deleting_status_text);
                progressDialog.startDialog();
                isSaving = true;
                data = sNotzData.getRawData(activity);
            }

            @Override
            public void doInBackground() {
                for (int i = 0; i < data.size(); i++) {
                    if (data.get(i).getNoteID() == mNoteID) {
                        data.remove(i);
                        break;
                    }
                }
                sNotzUtils.updateDataBase(data, activity);
            }

            @Override
            public void onPostExecute() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                progressDialog.dismissDialog();
                isSaving = false;
                Intent resultIntent = new Intent();
                resultIntent.putExtra("id", mNoteID);
                resultIntent.putExtra("action", "deleted");
                setResult(Activity.RESULT_OK, resultIntent);
                finish();
            }
        }.execute();
    }

    private void saveNote(boolean exitAfterSave) {
        if (isSaving) return;

        new sExecutor() {
            private final Activity activity = NoteActivity.this;
            private boolean isHidden, isUpdate;
            private int bgColor, noteId, txtColor;
            private List<sNotzEntry> data;
            private long timestamp;
            private ProgressDialog progressDialog;
            private String noteContent;

            @Override
            public void onPreExecute() {
                progressDialog = new ProgressDialog(activity);
                progressDialog.setIcon(R.mipmap.ic_launcher);
                progressDialog.setTitle(R.string.saving_status_text);
                progressDialog.startDialog();
                isSaving = true;
                if (isChecklist) {
                    noteContent = CheckLists.getChecklistString(getValidChecklistItems());
                } else {
                    noteContent = Objects.requireNonNull(mContents.getText()).toString().trim();
                }
                isHidden = mHidden.isChecked();
                bgColor = isChecklist ? android.R.color.transparent : mSelectedColorBg;
                txtColor = isChecklist ? sNotzColor.getAppAccentColor(activity) : mSelectedColorTxt;
                isUpdate = (mNoteID != -1);
                noteId = isUpdate ? mNoteID : sNotzUtils.generateNoteID(activity);
                timestamp = System.currentTimeMillis();

                data = sNotzData.getRawData(activity);
            }

            @Override
            public void doInBackground() {
                sNotzEntry entry = new sNotzEntry(noteContent, timestamp, isHidden, bgColor, txtColor, noteId);

                if (isUpdate) {
                    boolean updated = false;
                    for (int i = 0; i < data.size(); i++) {
                        if (data.get(i).getNoteID() == noteId) {
                            data.set(i, entry);
                            updated = true;
                            break;
                        }
                    }
                    if (!updated) {
                        data.add(entry);
                    }
                } else {
                    data.add(entry);
                }

                if (!isChecklist) {
                    sNotzColor.updateRandomColorCode(activity);
                }

                sNotzUtils.updateDataBase(data, activity);
            }

            @Override
            public void onPostExecute() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                progressDialog.dismissDialog();
                isSaving = false;

                mNoteID = noteId;
                mNote = noteContent;
                mSavedColorBg = bgColor;
                mSavedColorTxt = txtColor;
                mSavedHidden = isHidden;
                mSavedDate = timestamp;
                isNoteModified = false;

                hasSavedChanges = true;
                if (!"added".equals(lastSavedAction)) {
                    lastSavedAction = isUpdate ? "updated" : "added";
                }

                if (isChecklist) {
                    for (CheckListsEntry item : mData) {
                        item.isModified(false);
                    }
                }

                mChecklist.setVisibility(View.GONE);
                mReadingMode.setVisibility(isChecklist ? View.GONE : View.VISIBLE);

                if (!isChecklist) {
                    mColorBackground.setCardBackgroundColor(mSavedColorBg);
                    mScrollView.setBackgroundColor(mSavedColorBg);
                    mColorText.setCardBackgroundColor(mSavedColorTxt);
                    mContents.setTextColor(mSavedColorTxt);
                    mContents.setHintTextColor(mSavedColorTxt);
                }

                if (exitAfterSave) {
                    finishWithResult();
                }
                updateSaveButtonState();
            }
        }.execute();
    }

    private Intent buildResultIntent() {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("id", mNoteID);
        resultIntent.putExtra("action", lastSavedAction);
        resultIntent.putExtra("note", mNote);
        resultIntent.putExtra("date", mSavedDate);
        resultIntent.putExtra("hidden", mSavedHidden);
        resultIntent.putExtra("colorBackground", mSavedColorBg);
        resultIntent.putExtra("colorText", mSavedColorTxt);
        return resultIntent;
    }

    private void finishWithResult() {
        backupLastNote();
        if (hasSavedChanges) {
            setResult(Activity.RESULT_OK, buildResultIntent());
        }
        finish();
    }

    private boolean isNoteCleared() {
        return mNote != null && (mContents.getText() == null || mContents.getText().toString().trim().isEmpty());
    }

    private sExecutor exit() {
        return new sExecutor() {
            private boolean delete = false, mModified = false;
            private final Activity activity = NoteActivity.this;
            private ProgressDialog progressDialog;

            @Override
            public void onPreExecute() {
                progressDialog = new ProgressDialog(activity);
                progressDialog.setIcon(R.mipmap.ic_launcher);
                progressDialog.setTitle(R.string.applying_status_text);
                progressDialog.startDialog();
            }

            @Override
            public void doInBackground() {
                if (isChecklist) {
                    boolean isEmptyChecklist = getValidChecklistItems().isEmpty();
                    if (mNoteID == -1) {
                        delete = false;
                        mModified = !isEmptyChecklist;
                    } else {
                        delete = isEmptyChecklist;
                        mModified = hasUnsavedChanges();
                    }
                } else {
                    if (mNoteID == -1) {
                        delete = false;
                        mModified = hasUnsavedChanges();
                    } else {
                        delete = isNoteCleared();
                        mModified = hasUnsavedChanges();
                    }
                }
            }

            @Override
            public void onPostExecute() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                progressDialog.dismissDialog();
                if (delete) {
                    if (mNoteID == -1) {
                        finishWithResult();
                    } else {
                        String previewText = Objects.requireNonNull(isChecklist ? sNotzWidgets.getWidgetText(mNote) : mNote);
                        String[] words = previewText.split("\\s+");
                        new MaterialAlertDialogBuilder(activity)
                                .setIcon(R.mipmap.ic_launcher)
                                .setTitle(R.string.app_name)
                                .setMessage(getString(R.string.delete_sure_question, words.length <= 2 ? previewText :
                                        words[0] + " " + words[1] + " " + words[2] + "..."))
                                .setNeutralButton(R.string.exit, (dialogInterface, i) -> finishWithResult())
                                .setPositiveButton(R.string.delete, (dialogInterface, i) -> deleteNote())
                                .show();
                    }
                } else if (mModified) {
                    if (sCommonUtils.getBoolean("auto_save", false, activity)) {
                        saveNote(true);
                    } else {
                        new MaterialAlertDialogBuilder(activity)
                                .setIcon(R.mipmap.ic_launcher)
                                .setTitle(R.string.warning)
                                .setMessage(getString(R.string.discard_note))
                                .setNeutralButton(R.string.discard, (dialog, which) -> finishWithResult())
                                .setPositiveButton(R.string.save_exit, (dialog, which) -> saveNote(true))
                                .show();
                    }
                } else {
                    finishWithResult();
                }
            }
        };
    }

    private void backupLastNote() {
        String currentContent;
        if (isChecklist) {
            currentContent = CheckLists.getChecklistString(getValidChecklistItems());
        } else {
            currentContent = mContents.getText() != null ? mContents.getText().toString().trim() : "";
        }

        if (currentContent.isEmpty() && mNote != null && !mNote.trim().isEmpty()) {
            currentContent = mNote;
        }

        if (currentContent.isEmpty()) {
            return;
        }

        sFileUtils.create(currentContent, new File(getExternalFilesDir("autoBackup"), "lastNote.txt"));
    }

    private void updateSaveButtonState() {
        boolean canSave = hasValidContent() && hasUnsavedChanges();
        mSave.setEnabled(canSave);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isFinishing()) {
            backupLastNote();
        }
    }

}