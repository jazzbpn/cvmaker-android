package com.mobotechnology.cvmaker.module.form.education.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.form.commons.DragButtonIntertface;
import com.mobotechnology.cvmaker.module.form.commons.ItemTouchHelperAdapter;
import com.mobotechnology.cvmaker.module.form.commons.OnListItemDismissCallback;
import com.mobotechnology.cvmaker.module.form.commons.OnStartDragListener;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;

import java.util.ArrayList;
import java.util.Collections;

//import android.support.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;

public class EducationInfoAdapter extends RecyclerView.Adapter<EducationInfoAdapter.MyViewHolder>
        implements ItemTouchHelperAdapter {

    private Activity context;
    private ArrayList<EducationModel> dataList;
    private RecyclerView recyclerView;

    private final OnStartDragListener mDragStartListener;
    private final OnListItemDismissCallback onListItemDismissCallback;

    private final DragButtonIntertface dragButtonIntertface;


    public EducationInfoAdapter(Activity context, ArrayList<EducationModel> dataList, RecyclerView recyclerView,
                                OnStartDragListener dragStartListener) {
        this.context = context;
        this.dataList = dataList;
        this.recyclerView = recyclerView;
        this.mDragStartListener = dragStartListener;
        this.onListItemDismissCallback = (OnListItemDismissCallback) context;
        this.dragButtonIntertface = (DragButtonIntertface) context;
    }


    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        return new MyViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(R.layout.single_row_education_info, parent, false));

    }


    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, final int position) {

        try {

            (holder).collegeName.setText(dataList.get(position).getCollegeName());
            (holder).degreeTitle.setText(dataList.get(position).getDegreeName());
            (holder).startDate.setText(dataList.get(position).getStartDate());
            (holder).endDate.setText(dataList.get(position).getEndDate());
            (holder).summary.setText(dataList.get(position).getSummary());
            Log.d("ADAPTER-FLOW", holder.collegeName.getText().toString());

            (holder).frameLayout.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
//                        if (event.getActionMasked() ==
//                                MotionEvent.ACTION_DOWN) {
//                            mDragStartListener.onStartDrag(holder);
//                        }
                    return false;
                }
            });

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }


    @Override
    public int getItemCount() {
        return dataList.size();
    }

    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @Override
    public void onViewAttachedToWindow(@NonNull MyViewHolder holder) {
        super.onViewAttachedToWindow(holder);
    }


    /**
     * Insert a new item to the RecyclerView on a predefined position
     */
    public void insert(int position) {
        dataList.add(new EducationModel("", "", "", "", ""));
        notifyItemInserted(position);
        recyclerView.smoothScrollToPosition(dataList.size());
        AppUtils.showToast(context, context.getResources().getString(R.string.new_row_added));

    }


    /**
     * Remove a RecyclerView item containing a specified Data object
     */
    public void remove(int position) {
        saveRemovedModel(position);

        if (AppUtils.getDataFromPreferences(context, AppConstants.USE_SAVED_DETAILS) != null &&
                !AppUtils.getDataFromPreferences(context, AppConstants.USE_SAVED_DETAILS).isEmpty()) {
        }
        dataList.remove(position);
        notifyItemRemoved(position);
        recyclerView.smoothScrollToPosition(dataList.size());

    }

    /**
     * UNDO Snackbar
     */
    void undoSnackBar() {
        View view = context.findViewById(R.id.coordinator_layout);
        Snackbar snackbar = Snackbar.make(view, context.getResources().getString(R.string.undoDeleteMsz),
                Snackbar.LENGTH_LONG);
        snackbar.setAction(context.getResources().getString(R.string.undo), v -> undoRemovedItem());
        snackbar.show();
    }

    /**
     * UNDO RemovedItem
     */
    void undoRemovedItem() {
        dataList.add(removedPosition, removedModel);
        notifyItemInserted(removedPosition);
        recyclerView.smoothScrollToPosition(removedPosition);
        onListItemDismissCallback.notifyItemUpdated(dataList.size());

    }

    /**
     * Save REMOVED model
     */
    void saveRemovedModel(int position) {
        removedModel = dataList.get(position);
        removedPosition = position;
        undoSnackBar();
    }

    /**
     * Save deleted item model and position
     */
    private EducationModel removedModel;
    private int removedPosition;

    @Override
    public void onItemDismiss(int position) {
        saveRemovedModel(position);
        dataList.remove(position);
        notifyItemRemoved(position);
        onListItemDismissCallback.notifyItemUpdated(dataList.size());
    }

    @Override
    public boolean onItemMove(int fromPosition, int toPosition) {
        Collections.swap(dataList, fromPosition, toPosition);
        notifyItemMoved(fromPosition, toPosition);
        return true;
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {

        private EditText collegeName, degreeTitle, startDate, endDate, summary;
        private FrameLayout frameLayout;
        private ImageView dragImageView;

        public MyViewHolder(View itemView) {
            super(itemView);
            collegeName = itemView.findViewById(R.id.collegeName);
            degreeTitle = itemView.findViewById(R.id.degreeTitle);
            startDate = itemView.findViewById(R.id.startDate);
            endDate = itemView.findViewById(R.id.endDate);
            summary = itemView.findViewById(R.id.summary);
            frameLayout = itemView.findViewById(R.id.item);
            dragImageView = itemView.findViewById(R.id.drag_image_view);

            dragImageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dragButtonIntertface.onDragButtonClicked();
                }
            });

            collegeName.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        dataList.get(getAdapterPosition()).setCollegeName(s + "");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            degreeTitle.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        dataList.get(getAdapterPosition()).setDegreeName(s + "");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            startDate.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        dataList.get(getAdapterPosition()).setStartDate(s + "");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            endDate.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        dataList.get(getAdapterPosition()).setEndDate(s + "");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            summary.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                }

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        dataList.get(getAdapterPosition()).setSummary(s + "");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

        }
    }
}
