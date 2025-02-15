package com.castify.tv.utils;

import androidx.leanback.widget.HorizontalGridView;
import androidx.leanback.widget.RowPresenter;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class FragmentViewModel extends ViewModel {
    private final MutableLiveData<Integer> selectedPosition = new MutableLiveData<>();
    private final MutableLiveData<Integer> selectedRowItemPosition = new MutableLiveData<>();
    private final MutableLiveData<HorizontalGridView> selectedRowViewHolder = new MutableLiveData<>();

    public LiveData<Integer> getSelectedPosition() {
        return selectedPosition;
    }

    public void setSelectedPosition(int position) {
        selectedPosition.setValue(position);
    }

    public MutableLiveData<Integer> getSelectedRowItemPosition() {
        return selectedRowItemPosition;
    }

    public void setSelectedRowItemPosition(int position) {
        selectedRowItemPosition.setValue(position);
    }

    public MutableLiveData<HorizontalGridView> getSelectedRowViewHolder() {
        return selectedRowViewHolder;
    }

    public void setSelectedRowViewHolder(HorizontalGridView viewHolder) {
        selectedRowViewHolder.setValue(viewHolder);
    }
}
