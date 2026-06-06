package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.view.GestureDetectorCompat;
import androidx.recyclerview.widget.RecyclerView;

public class ItemDecorationTouchListener implements RecyclerView.OnItemTouchListener {

    private GestureDetectorCompat gestureDetector;
    private OnItemClickListener listener;

    public ItemDecorationTouchListener(Context context, RecyclerView recyclerView, OnItemClickListener listener) {
        this.listener = listener;
        gestureDetector = new GestureDetectorCompat(context, new ItemDecorationGestureListener(recyclerView));
    }

    @Override
    public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
        gestureDetector.onTouchEvent(e);
        return false;
    }

    @Override
    public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
        gestureDetector.onTouchEvent(e);
    }

    @Override
    public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
        // Not needed for this example
    }

    private class ItemDecorationGestureListener extends GestureDetector.SimpleOnGestureListener {

        private RecyclerView recyclerView;

        public ItemDecorationGestureListener(RecyclerView recyclerView) {
            this.recyclerView = recyclerView;
        }

        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            // Get the clicked view and its position
            View itemView = recyclerView.findChildViewUnder(e.getX(), e.getY());
            int position = recyclerView.getChildAdapterPosition(itemView);
            if (position == RecyclerView.NO_POSITION) {
                if (listener != null) {
                    listener.onItemClick(position);
                }
                return true;
            }

            return false;
        }
    }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }
}
