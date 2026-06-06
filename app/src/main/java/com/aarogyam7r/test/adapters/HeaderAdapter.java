//package com.aarogyam7r.app.adapters;
//
//import android.content.Context;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.aarogyam7r.app.R;
//import com.aarogyam7r.app.helpers.IncompleteDataGet;
//import com.cruxlab.sectionedrecyclerview.lib.BaseSectionAdapter;
//import com.cruxlab.sectionedrecyclerview.lib.SectionAdapter;
//
//import org.json.JSONArray;
//import org.json.JSONException;
//
//import java.util.ArrayList;
//
//public class HeaderAdapter extends RecyclerView.Adapter<HeaderAdapter.MyItemViewHolder> implements StickyRecyclerHeadersAdapter<HeaderAdapter.MyHeaderViewHolder> {
//
////    private static ArrayList<RecyclerView> rv_leader = new ArrayList<>();
//    ArrayList<String> date;
//    Context context;
//    RecyclerView rv_leader;
//
//    public HeaderAdapter(Context context, ArrayList<String> date) {
//        this.date = date;
//        this.context = context;
//    }
//
//    @NonNull
//    @Override
//    public MyItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
//        View view = inflater.inflate(R.layout.list_card_date_item, parent, false);
//        return new HeaderAdapter.MyItemViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull MyItemViewHolder holder, int position) {
//        JSONArray jsonArray = IncompleteDataGet.getCardsDataFromDate(context, date.get(position));
//        JSONArray newJsonArray = new JSONArray();
//        for (int i = jsonArray.length() - 1; i >= 0; i--) {
//            try {
//                newJsonArray.put(jsonArray.get(i));
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }
//        }
//
//        IncompleteCardsListAdapter incompleteCardsListAdapter = new IncompleteCardsListAdapter(context, newJsonArray);
//        rv_leader.setAdapter(incompleteCardsListAdapter);
//
//        holder.tvDate.setText(date.get(position));
////        holder.main_layout.setVisibility(View.GONE);
//    }
//
//    @Override
//    public long getHeaderId(int position) {
//        return date.size();
//    }
//
//    @Override
//    public MyHeaderViewHolder onCreateHeaderViewHolder(ViewGroup parent) {
//        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
//        View view = inflater.inflate(R.layout.list_card_date_item, parent, false);
//        return new HeaderAdapter.MyHeaderViewHolder(view);
//    }
//
//    @Override
//    public void onBindHeaderViewHolder(MyHeaderViewHolder holder, int position) {
//        holder.tvDate.setText(date.get(position));
//    }
//
//    @Override
//    public int getItemCount() {
//        return date.size();
//    }
//
////    @Override
////    public void onBindItemViewHolder(MyItemViewHolder holder, int position) {
////        IncompleteCardsListAdapter incompleteCardsListAdapter = new IncompleteCardsListAdapter(context, jsonArray);
////        rv_leader.setAdapter(incompleteCardsListAdapter);
////
////        holder.main_layout.setVisibility(View.GONE);
////    }
//
//    public class MyHeaderViewHolder extends RecyclerView.ViewHolder {
//
//        TextView tvDate;
//        TextView text_show;
//        ImageView img_show;
//        LinearLayout lv_main, main_layout;
//
//        public MyHeaderViewHolder(View itemView) {
//            super(itemView);
//            img_show = itemView.findViewById(R.id.img_show);
//            lv_main = itemView.findViewById(R.id.lv_main);
//            main_layout = itemView.findViewById(R.id.main_layout);
//            text_show = itemView.findViewById(R.id.text_show);
//            tvDate = itemView.findViewById(R.id.tv_date);
//        }
//
//        public void bindHeader(String text) {
//            tvDate.setText(text);
//        }
//    }
//
//    public class MyItemViewHolder extends RecyclerView.ViewHolder {
//        TextView tvDate;
//        TextView text_show;
//        ImageView img_show;
//        LinearLayout lv_main, main_layout;
//        public MyItemViewHolder(View itemView) {
//            super(itemView);
////            rv_leader.add(itemView.findViewById(R.id.rv_leader));
//            rv_leader = itemView.findViewById(R.id.rv_leader);
//            img_show = itemView.findViewById(R.id.img_show);
//            lv_main = itemView.findViewById(R.id.lv_main);
//            main_layout = itemView.findViewById(R.id.main_layout);
//            text_show = itemView.findViewById(R.id.text_show);
//            tvDate = itemView.findViewById(R.id.tv_date);
//        }
//    }
//}
