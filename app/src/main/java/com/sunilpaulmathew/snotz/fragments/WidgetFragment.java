package com.sunilpaulmathew.snotz.fragments;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.sunilpaulmathew.snotz.R;
import com.sunilpaulmathew.snotz.activities.CreateWidgetActivity;
import com.sunilpaulmathew.snotz.adapters.WidgetAdapter;
import com.sunilpaulmathew.snotz.providers.WidgetProvider;
import com.sunilpaulmathew.snotz.utils.Utils;
import com.sunilpaulmathew.snotz.utils.dialogs.SortOptionsDialog;
import com.sunilpaulmathew.snotz.utils.sNotzColor;
import com.sunilpaulmathew.snotz.utils.sNotzData;
import com.sunilpaulmathew.snotz.utils.sNotzUtils;
import com.sunilpaulmathew.snotz.utils.serializableItems.sNotzEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import in.sunilpaulmathew.sCommon.CommonUtils.sCommonUtils;
import in.sunilpaulmathew.sCommon.CommonUtils.sExecutor;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on October 19, 2021
 * Based mainly on the following Stack Overflow discussions
 * Reference 1: https://stackoverflow.com/questions/34588501/how-to-create-an-android-widget-with-options
 * Reference 2: https://stackoverflow.com/questions/6264809/how-to-build-a-simple-android-widget
 */
public class WidgetFragment extends Fragment {

    private static int mAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private RecyclerView mRecyclerView;
    private WidgetAdapter.OnItemClickListener mClickListener;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mRootView = inflater.inflate(R.layout.fragment_widget, container, false);

        ContentLoadingProgressBar mProgress = mRootView.findViewById(R.id.progress);
        MaterialButton mAddIcon = mRootView.findViewById(R.id.add_note_icon);
        MaterialButton mSortButton = mRootView.findViewById(R.id.sort_button);
        mRecyclerView = mRootView.findViewById(R.id.recycler_view);

        mRecyclerView.setLayoutManager(new LinearLayoutManager(requireActivity()));

        mClickListener = (position, noteID) -> {
            sCommonUtils.saveString("appwidget" + mAppWidgetId, String.valueOf(noteID), requireActivity());
            createWidget(false, mAppWidgetId);
        };

        mAddIcon.setIconTint(ColorStateList.valueOf(sNotzColor.isRandomColorScheme(requireActivity()) ? sNotzColor.getMaterial3Colors(0, sCommonUtils.getColor(R.color.color_teal, requireActivity()), requireActivity()) : sNotzColor.getAccentColor(requireActivity())));
        mAddIcon.setTextColor(sNotzColor.isRandomColorScheme(requireActivity()) ? sNotzColor.getMaterial3Colors(0, sCommonUtils.getColor(R.color.color_teal, requireActivity()), requireActivity()) : sNotzColor.getAccentColor(requireActivity()));
        mAddIcon.setBackgroundColor(sNotzColor.isRandomColorScheme(requireActivity()) ? sNotzColor.getMaterial3Colors(1, sCommonUtils.getColor(R.color.color_white, requireActivity()), requireActivity()) : sNotzColor.getTextColor(requireActivity()));
        mAddIcon.setStrokeColor(ColorStateList.valueOf(sNotzColor.isRandomColorScheme(requireActivity()) ? sNotzColor.getMaterial3Colors(1, sCommonUtils.getColor(R.color.color_white, requireActivity()), requireActivity()) : sNotzColor.getTextColor(requireActivity())));
        mProgress.setBackgroundColor(sCommonUtils.getColor(R.color.color_black, requireActivity()));
        mProgress.setIndeterminateTintList(ColorStateList.valueOf(sNotzColor.getAppAccentColor(requireActivity())));
        mSortButton.setIconTint(ColorStateList.valueOf(sNotzColor.getAppAccentColor(requireActivity())));

        Intent intent = requireActivity().getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null) {
            mAppWidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        if (mAppWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            requireActivity().finish();
        }

        loadUI(mProgress).execute();

        mAddIcon.setOnClickListener(v -> {
            Intent createNewIntent = new Intent(requireActivity(), CreateWidgetActivity.class);
            createWidget.launch(createNewIntent);
        });

        mSortButton.setOnClickListener(v -> new SortOptionsDialog(requireActivity()) {
            @Override
            public void onItemClicked() {
                loadUI(mProgress).execute();
            }
        });

        return mRootView;
    }

    private sExecutor loadUI(ContentLoadingProgressBar progressBar) {
        return new sExecutor() {
            private List<sNotzEntry> data;
            @Override
            public void onPreExecute() {
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void doInBackground() {
                data = getData(requireActivity());
            }

            @Override
            public void onPostExecute() {
                if (!isAdded()) return;
                mRecyclerView.setAdapter(new WidgetAdapter(data, mClickListener));
                progressBar.setVisibility(View.GONE);
            }
        };
    }

    private static List<sNotzEntry> getData(Activity activity) {
        List<sNotzEntry> mData = new ArrayList<>();
        for (sNotzEntry item : sNotzData.getData(activity, null)) {
            if (!item.isHidden()) {
                mData.add(item);
            }
        }
        return mData;
    }

    private void createWidget(boolean createNew, int mAppWidgetId) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(requireActivity());
        WidgetProvider.update(appWidgetManager, mAppWidgetId, requireActivity());
        Intent resultValue = new Intent();
        resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mAppWidgetId);
        requireActivity().setResult(Activity.RESULT_OK, resultValue);
        if (!createNew) {
            requireActivity().finish();
        }
    }

    ActivityResultLauncher<Intent> createWidget = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    new sExecutor() {
                        private int colorBackground, colorText, id;
                        private List<sNotzEntry> data;
                        private String note;
                        @Override
                        public void onPreExecute() {
                            Intent intent = result.getData();
                            id = Objects.requireNonNull(intent).getIntExtra("id", Integer.MIN_VALUE);
                            colorBackground = intent.getIntExtra("colorBackground", Integer.MIN_VALUE);
                            colorText = intent.getIntExtra("colorText", Integer.MIN_VALUE);
                            note = intent.getStringExtra("note");
                            data = sNotzData.getRawData(requireActivity());
                        }

                        @Override
                        public void doInBackground() {
                            data.add(new sNotzEntry(note, System.currentTimeMillis(), false, colorBackground, colorText, id));
                            sNotzUtils.updateDataBase(data, requireActivity());
                            if (mAppWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                sCommonUtils.saveString("appwidget" + mAppWidgetId, String.valueOf(id), requireActivity());
                                createWidget(true, mAppWidgetId);
                                Utils.updateWidgets(requireActivity());
                            }
                        }

                        @Override
                        public void onPostExecute() {
                            requireActivity().finish();
                        }
                    }.execute();
                }
            }
    );

}