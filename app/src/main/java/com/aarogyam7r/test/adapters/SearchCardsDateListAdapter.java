package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.graphics.Canvas;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.activities.SearchCard;
import com.aarogyam7r.test.helpers.Common;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class SearchCardsDateListAdapter extends RecyclerView.Adapter<SearchCardsDateListAdapter.MyViewHolder> {

    private Context context;
    public static final int VIEW_TYPE_HEADER = 0;
    public static final int VIEW_TYPE_ITEM = 1;
    private String whichScreen;
    ArrayList<String> datesList, finalDatesList;
    private IncompleteCardsListAdapter incompleteCardsListAdapter;
    JSONArray jsonArray;
    ItemClickListener listener;
    SearchCardsListAdapter searchCardsListAdapter;
    String searchQuery;

    public SearchCardsDateListAdapter(Context context, ArrayList<String> datesList, ArrayList<String> finalDatesList, JSONArray jsonArray, String searchQuery, ItemClickListener listener) {
        this.datesList = datesList;
        this.context = context;
        this.jsonArray = jsonArray;
        this.finalDatesList = finalDatesList;
        this.searchQuery = searchQuery;
        this.listener = listener;
    }

    public interface ItemClickListener {
        void onItemClick(String value , View v, String cardId, JSONObject jsonObject);
        void searchLinkedCardsClick(String searchQuery);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.list_card_date_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return datesList.size();
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {
        JSONArray jsonArray1 = SearchCard.Companion.getCardsDataFromDate(jsonArray, datesList.get(position));

        searchCardsListAdapter = new SearchCardsListAdapter(context, jsonArray1, searchQuery, new SearchCardsListAdapter.ItemClickListener() {
            @Override
            public void onItemClick(View v, JSONObject jsonObject, String cardId) {
                switch (v.getId()) {
                    case R.id.img_2:
                    case R.id.otherDeliverBtn:
                        Common.showLoading(context);
                        listener.onItemClick("DELIVERED", v, cardId, jsonObject);
                        break;
                    case R.id.img_1:
                        Common.showLoading(context);
                        listener.onItemClick("UNDELIVERED", v, cardId, jsonObject);
                        break;
                    case R.id.frame_lv:
                        listener.onItemClick("", v, cardId, jsonObject);
                        break;
                }
            }

            @Override
            public void searchLinkedCardsClick(String searchQuery) {
                listener.searchLinkedCardsClick(searchQuery);
            }
        });
        setUpTouchHelper(jsonArray1, holder.rv_leader);
        holder.rv_leader.setAdapter(searchCardsListAdapter);

        holder.tvDate.setText(finalDatesList.get(position));
        holder.main_layout.setVisibility(View.VISIBLE);

        holder.main_layout.setOnClickListener(v -> {
            if (holder.text_show.getText().toString().equals("Hide")) {
                holder.rv_leader.setVisibility(View.GONE);
                holder.text_show.setText("Show");
                holder.img_show.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_baseline_keyboard_arrow_down_24));
            } else {
                holder.text_show.setText("Hide");
                holder.rv_leader.setVisibility(View.VISIBLE);
                holder.img_show.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_baseline_keyboard_arrow_up_24));
            }
        });
    }

    private void setUpTouchHelper(JSONArray cardArray, RecyclerView rvLeader) {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                String cardId = "";
                try {
                    JSONObject jsonObject = cardArray.getJSONObject(position);
                    cardId = jsonObject.getString("_id");

                    if (jsonObject.getString("status").equalsIgnoreCase("SUBMITTED")) {
                        View v = viewHolder.itemView.findViewById(R.id.img_1);
                        switch (direction) {
                            case ItemTouchHelper.LEFT:
                                Common.showLoading(context);
                                listener.onItemClick("UNDELIVERED", v, cardId, jsonObject);
                                break;
                            case ItemTouchHelper.RIGHT:
                                Common.showLoading(context);
                                listener.onItemClick("DELIVERED", v, cardId, jsonObject);
                                break;
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                int position = viewHolder.getBindingAdapterPosition();
                try {
                    JSONObject jsonObject = cardArray.getJSONObject(position);
                    if (jsonObject.getString("status").equalsIgnoreCase("SUBMITTED")) {
                        new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                                .addSwipeLeftBackgroundColor(ContextCompat.getColor(context, R.color.red))
                                .addSwipeLeftActionIcon(R.drawable.baseline_sms_failed_24)
                                .addSwipeLeftLabel("Undelivered")
                                .setSwipeLeftLabelColor(R.color.white)
                                .addSwipeRightBackgroundColor(ContextCompat.getColor(context, R.color.green))
                                .addSwipeRightActionIcon(R.drawable.baseline_local_post_office_24)
                                .addSwipeRightLabel("Delivered")
                                .setSwipeRightLabelColor(R.color.white)
                                .create()
                                .decorate();
                        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);

        itemTouchHelper.attachToRecyclerView(rvLeader);
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return VIEW_TYPE_HEADER;
        } else {
            return VIEW_TYPE_ITEM;
        }
    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate;
        TextView text_show;
        ImageView img_show;
        LinearLayout lv_main, main_layout;
        RecyclerView rv_leader;

        MyViewHolder(View itemView) {
            super(itemView);
            text_show = itemView.findViewById(R.id.tvHideShow);
            tvDate = itemView.findViewById(R.id.tvDate);
            rv_leader = itemView.findViewById(R.id.rvMain);
            img_show = itemView.findViewById(R.id.ivHideShow);
            lv_main = itemView.findViewById(R.id.btnHideShow);
            main_layout = itemView.findViewById(R.id.headerLayout);
        }
    }
}
