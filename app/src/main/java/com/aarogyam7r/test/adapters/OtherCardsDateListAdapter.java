package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.helpers.Common;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class OtherCardsDateListAdapter extends RecyclerView.Adapter<OtherCardsDateListAdapter.MyViewHolder> {

    private Context context;
    public static final int VIEW_TYPE_HEADER = 0;
    public static final int VIEW_TYPE_ITEM = 1;
    private String whichScreen;
    ArrayList<String> datesList, finalDatesList;
    private IncompleteCardsListAdapter incompleteCardsListAdapter;
    JSONArray jsonArray;
    ItemClickListener listener;

    public OtherCardsDateListAdapter(Context context, ArrayList<String> datesList, ArrayList<String> finalDatesList, JSONArray jsonArray, ItemClickListener listener) {
        this.datesList = datesList;
        this.whichScreen = whichScreen;
        this.context = context;
        this.finalDatesList = finalDatesList;
        this.jsonArray = jsonArray;
        this.listener = listener;
    }

    public interface ItemClickListener {
        void onItemClick(String value , View v, String cardId, JSONObject jsonObject);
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
        try {
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                if (jsonObject.getString("date").equals(datesList.get(position))) {
                    JSONArray cardArray = jsonObject.getJSONArray("data");
                    OtherCardsListAdapter otherCardsListAdapter = new OtherCardsListAdapter(context, cardArray, new OtherCardsListAdapter.ItemClickListener() {
                        @Override
                        public void onItemClick(View v, int position, String cardId, JSONObject jsonObject1) {
                            switch (v.getId()) {
                                case R.id.img_2:
                                    Common.showLoading(context);
                                    listener.onItemClick("DELIVERED", v, cardId, jsonObject1);
                                    break;
                                case R.id.frame_lv:
                                    listener.onItemClick("DELIVERED", v, cardId, jsonObject1);
                                    break;
                            }
                        }
                    });
                    holder.rv_leader.setAdapter(otherCardsListAdapter);
                    break;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        holder.tvDate.setText(finalDatesList.get(position).toUpperCase(Locale.ROOT));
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

//        holder.lv_main.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (mDataList.get(position).getIschech()) {
//                    holder.rv_leader.setVisibility(View.VISIBLE);
//                    mDataList.get(position).setIschech(false);
//
//
//                    holder.text_show.setText("Hide");
//                    holder.img_show.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_baseline_keyboard_arrow_up_24));
//
//                } else {
//
//                    holder.rv_leader.setVisibility(View.GONE);
//                    mDataList.get(position).setIschech(true);
//
//                    holder.text_show.setText("Show");
//                    holder.img_show.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_baseline_keyboard_arrow_down_24));
//
//                }
//
//            }
//        });

    }

//    @Override
//    public Filter getFilter() {
//
//        return new Filter() {
//            @Override
//            protected FilterResults performFiltering(CharSequence keyword) {
//                Log.d("TAG_filter", "performFiltering: "+mFilterDataList.size());
//
//                ArrayList<Datum> filterData = new ArrayList<>();
//                if (keyword == null || keyword.length() == 0) {
//                    filterData.addAll(mFilterDataList);
//                } else {
//                    String filterWord = keyword.toString().toLowerCase().trim();
//                    for (Datum item : mFilterDataList) {
//                        for (Datum__1 dataItem: item.getData()) {
//                            if (dataItem.getName().toLowerCase().contains(filterWord) ||
//                                    dataItem.getPhone().toLowerCase().contains(filterWord) ||
//                                    dataItem.getUniqueNumber().toLowerCase().contains(filterWord) ) {
//                                filterData.add(item);
//                            }
//                        }
//                    }
//                }
//                FilterResults results = new FilterResults();
//                results.values = filterData;
//
//                return results;
//            }
//
//            @Override
//            protected void publishResults(CharSequence charSequence, FilterResults results) {
//                mDataList.clear();
//                mDataList.addAll((List<Datum>) results.values);
//                flag = "";
//                notifyDataSetChanged();
//            }
//        };
//
//    }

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
