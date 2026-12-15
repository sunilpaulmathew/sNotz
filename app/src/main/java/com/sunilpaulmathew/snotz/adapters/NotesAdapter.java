package com.sunilpaulmathew.snotz.adapters;

import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textview.MaterialTextView;
import com.sunilpaulmathew.snotz.R;
import com.sunilpaulmathew.snotz.utils.AppSettings;
import com.sunilpaulmathew.snotz.utils.sNotzWidgets;
import com.sunilpaulmathew.snotz.utils.serializableItems.sNotzEntry;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import in.sunilpaulmathew.sCommon.CommonUtils.sCommonUtils;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on October 13, 2020
 */
public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.ViewHolder> {

    private final int spanCount;
    private final List<sNotzEntry> data;
    private int mExpandPosition = RecyclerView.NO_POSITION;

    private final ClickListener clickListener;

    public NotesAdapter(List<sNotzEntry> data, int spanCount, ClickListener clickListener) {
        this.data = data;
        this.spanCount = spanCount;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public NotesAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View rowItem = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycle_view_main, parent, false);
        return new ViewHolder(rowItem);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        holder.bind(spanCount);

        holder.mExpand.setOnClickListener(v -> setExpandStatus(holder.getBindingAdapterPosition()));

        holder.mMenu.setOnClickListener(v -> clickListener.onMenuClick(this.data.get(holder.getBindingAdapterPosition()), holder.getBindingAdapterPosition(), holder.getBindingAdapterPosition() == mExpandPosition));

        AppSettings.setSlideInAnimation(holder.mContents, holder.getBindingAdapterPosition());
    }

    public void updateData(List<sNotzEntry> newData) {
        final List<sNotzEntry> oldList = new ArrayList<>(this.data);
        final List<sNotzEntry> newList = (newData != null) ? new ArrayList<>(newData) : Collections.emptyList();

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return oldList.size();
            }

            @Override
            public int getNewListSize() {
                return newList.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                return oldList.get(oldItemPosition).getNoteID() == newList.get(newItemPosition).getNoteID();
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                sNotzEntry oldItem = oldList.get(oldItemPosition);
                sNotzEntry newItem = newList.get(newItemPosition);
                return oldItem.getNoteID() == newItem.getNoteID()
                        && oldItem.isHidden() == newItem.isHidden()
                        && oldItem.getColorBackground() == newItem.getColorBackground()
                        && oldItem.getColorText() == newItem.getColorText()
                        && oldItem.getTimeStamp() == newItem.getTimeStamp()
                        && Objects.equals(oldItem.getNote(), newItem.getNote());
            }
        });

        this.data.clear();
        this.data.addAll(newList);

        diffResult.dispatchUpdatesTo(this);
    }

    private void setExpandStatus(int position) {
        if (mExpandPosition != position) {
            notifyItemChanged(mExpandPosition);
            mExpandPosition = position;
            clickListener.scrollToPosition(position);
        } else {
            mExpandPosition = RecyclerView.NO_POSITION;
        }
        notifyItemChanged(position);
    }

    @Override
    public int getItemCount() {
        return this.data.size();
    }

    public void reset() {
        setExpandStatus(RecyclerView.NO_POSITION);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final AppCompatImageButton mExpand, mMenu, mLock;
        private final ContentLoadingProgressBar mProgress;
        private final MaterialTextView mContents, mDate;
        private final MaterialCardView mRVCard;

        public ViewHolder(View view) {
            super(view);
            this.mExpand = view.findViewById(R.id.expand);
            this.mMenu = view.findViewById(R.id.menu);
            this.mLock = view.findViewById(R.id.lock);
            this.mProgress = view.findViewById(R.id.progress);
            this.mContents = view.findViewById(R.id.contents);
            this.mDate = view.findViewById(R.id.date);
            this.mRVCard = view.findViewById(R.id.rv_card);

            view.setOnClickListener(v -> clickListener.onItemClick(data.get(getBindingAdapterPosition()), getBindingAdapterPosition(), getBindingAdapterPosition() == mExpandPosition));
        }

        private void bind(int spanCount) {
            int layoutPosition = getBindingAdapterPosition();
            sNotzEntry notesEntry = data.get(layoutPosition);
            if (notesEntry.isChecklist()) {
                mContents.setText(sNotzWidgets.getWidgetText(notesEntry.getNote()));
            } else {
                mContents.setText(notesEntry.getNote());
            }
            mContents.setTextColor(notesEntry.getColorText());
            mContents.setTextSize(TypedValue.COMPLEX_UNIT_SP, sCommonUtils.getInt("font_size", 18, itemView.getContext()));
            mContents.setTypeface(null, AppSettings.getStyle(itemView.getContext()));
            mContents.setMaxLines(mExpandPosition != layoutPosition ? 1 : Integer.MAX_VALUE);

            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) mContents.getLayoutParams();
            if (mExpandPosition != layoutPosition) {
                mExpand.setImageDrawable(sCommonUtils.getDrawable(R.drawable.ic_expand, itemView.getContext()));
                params.setMargins(getMarginInPx(0), getMarginInPx(0), getMarginInPx(80), getMarginInPx(0));
            } else {
                mExpand.setImageDrawable(sCommonUtils.getDrawable(R.drawable.ic_collapse, itemView.getContext()));
                params.setMargins(getMarginInPx(0), getMarginInPx(30), getMarginInPx(0), getMarginInPx(20));
            }
            mContents.setLayoutParams(params);

            mExpand.setVisibility(spanCount > 1 ? View.GONE : View.VISIBLE);
            mExpand.setColorFilter(notesEntry.getColorText());
            mMenu.setColorFilter(notesEntry.getColorText());
            mRVCard.setCardBackgroundColor(notesEntry.getColorBackground());
            mDate.setText(DateFormat.getDateTimeInstance().format(notesEntry.getTimeStamp()));
            mDate.setTextColor(notesEntry.getColorText());
            mDate.setVisibility(View.VISIBLE);
            mLock.setImageDrawable(sCommonUtils.getDrawable(notesEntry.isHidden() ? R.drawable.ic_lock :  notesEntry.isChecklist() ? R.drawable.ic_checklist : R.drawable.ic_lock_opened, itemView.getContext()));
            mLock.setColorFilter(notesEntry.getColorText());
            mLock.setVisibility(notesEntry.isChecklist() || notesEntry.isHidden() ? View.VISIBLE : View.GONE);
            mProgress.setIndeterminateTintList(ColorStateList.valueOf(notesEntry.getColorText()));
        }

        private int getMarginInPx(int marginInDp) {
            return  (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    marginInDp,
                    mContents.getContext().getResources().getDisplayMetrics()
            );
        }
    }

    public interface ClickListener {
        void onItemClick(sNotzEntry entry, int position, boolean isPositionExpanded);

        void onMenuClick(sNotzEntry entry, int position, boolean isPositionExpanded);

        void scrollToPosition(int position);
    }

}