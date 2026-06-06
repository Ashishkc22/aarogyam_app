package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;

import java.util.Locale;

public class RecyclerItemDecoration extends RecyclerView.ItemDecoration {

    Context context;
    int headerOffset;
    boolean sticky;
    SectionCallback sectionCallback;
    View headerView;
    private OnClickListener listener;
    TextView tvTitle;
    public static TextView text_show;
    LinearLayout lv_main;

    public RecyclerItemDecoration(Context con, int headerHeight, boolean isSticky, SectionCallback callback) {
        context = con;
        headerOffset = headerHeight;
        sticky = isSticky;
        sectionCallback = callback;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);
        int pos = parent.getChildAdapterPosition(view);
        if (sectionCallback.isSection(pos)) {
            outRect.top = headerOffset;
        }
        if (pos != RecyclerView.NO_POSITION) {
            view.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(pos);
                }
            });
        }
    }

    public interface OnClickListener {
        void onItemClick(int position);
    }

    public static void hideTextChange() {
        text_show.setText("Hide");
    }

    public static void showTextChange() {
        text_show.setText("Show");
    }

    public static String text_showText() {
        return text_show.getText().toString();
    }

    @Override
    public void onDrawOver(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.onDrawOver(c, parent, state);
        if (headerView == null) {
            headerView = inflateHeader(parent);
            tvTitle = (TextView) headerView.findViewById(R.id.tvDate);
            lv_main = headerView.findViewById(R.id.lv_main);
            text_show = headerView.findViewById(R.id.tvHideShow);
            fixLayoutSize(headerView, parent);
        }
        String prevTitle = "";
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            int childPos = parent.getChildAdapterPosition(child);
            String title = sectionCallback.getSectionHeaderName(childPos);
            tvTitle.setText(title.toUpperCase(Locale.ROOT));
            tvTitle.setVisibility(View.VISIBLE);

            if (!prevTitle.equalsIgnoreCase(title) || sectionCallback.isSection(childPos)) {
                drawHeader(c, child, headerView);
                prevTitle = title;
            }
        }
    }

    private void drawHeader(Canvas c, View child, View headerView) {
        c.save();
        if (sticky) {
            c.translate(0, Math.max(0, child.getTop() - headerView.getHeight()));
        } else {
            c.translate(0, child.getTop() - headerView.getHeight());
        }
        headerView.draw(c);
        c.restore();
    }


    public void fixLayoutSize(View view, ViewGroup viewGroup) {
        int widthSpec = View.MeasureSpec.makeMeasureSpec(viewGroup.getWidth(), View.MeasureSpec.EXACTLY);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(viewGroup.getHeight(), View.MeasureSpec.UNSPECIFIED);
        int childWidth = ViewGroup.getChildMeasureSpec(widthSpec, viewGroup.getPaddingLeft() + viewGroup.getPaddingRight(), view.getLayoutParams().width);
        int childHeight = ViewGroup.getChildMeasureSpec(heightSpec, viewGroup.getPaddingTop() + viewGroup.getPaddingBottom(), view.getLayoutParams().height);

        view.measure(childWidth, childHeight);
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
    }

    private View inflateHeader(RecyclerView recyclerView) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_card_date_item, recyclerView, false);

        view.setOnClickListener(v -> {
            Toast.makeText(context, "Clicked", Toast.LENGTH_SHORT).show();
        });
        return view;
    }

    public interface SectionCallback {
        boolean isSection(int pos);

        String getSectionHeaderName(int pos);
    }
}
