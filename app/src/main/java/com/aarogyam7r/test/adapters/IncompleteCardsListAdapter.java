package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.helpers.Common;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IncompleteCardsListAdapter extends RecyclerView.Adapter<IncompleteCardsListAdapter.MyViewHolder> {

    private Context context;
    String flag;
    JSONArray jsonArray;
    ItemClickListener clickListener;

    public IncompleteCardsListAdapter(Context context, JSONArray jsonArray, ItemClickListener clickListener) {
        this.context = context;
        this.jsonArray = jsonArray;
        this.clickListener = clickListener;
    }

    public interface ItemClickListener {
        void onItemClick(View v, JSONObject jsonObject);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.list_incomplete_card_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return jsonArray.length();
    }

    @Override
    public void onBindViewHolder(@NonNull final MyViewHolder holder, final int position) {

        try {
            JSONObject jsonObject = jsonArray.getJSONObject(position);
            Glide.with(context).load(jsonObject.getString("image")).
                    placeholder(R.color.grey_light).into(holder.img_main);

            String trimmedString = jsonObject.getString("s_no").replaceAll("^0+", "");
            holder.tvCounter.setText(trimmedString);

            holder.text_name.setText(jsonObject.getString("name"));
            holder.text_fname.setText(jsonObject.getString("father_husband_name"));
            String inputText = jsonObject.getString("birth_year");
            Pattern numberPattern = Pattern.compile("\\d+");
            Matcher numberMatcher = numberPattern.matcher(inputText);
            boolean containsOnlyNumbers = numberMatcher.matches();
            String yobAndYears;
            if (containsOnlyNumbers) {
                yobAndYears = jsonObject.getString("birth_year") + " / " + Common.calculateAge(Integer.parseInt(jsonObject.getString("birth_year"))) + " Years";
            } else {
                yobAndYears = jsonObject.getString("birth_year");
            }
            holder.text_yob.setText(yobAndYears);
            holder.text_gender.setText(jsonObject.getString("gender"));

            String originalNum = jsonObject.getString("phone");
            int startIndex = 3;
            int endIndex = 7;
            String replacementText = "XXXX";

            SpannableString spannableString = new SpannableString(originalNum);
            spannableString.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            StringBuilder modifiedTextBuilder = new StringBuilder(spannableString);
            modifiedTextBuilder.replace(startIndex, endIndex, replacementText);
            String modifiedText = modifiedTextBuilder.toString();

            holder.text_mno.setText(modifiedText);

            holder.text_address.setText(jsonObject.getString("address"));

            holder.text_stats.setText("INCOMPLETE");

            if (!jsonObject.getString("emergency_contact").equals("")) {
                holder.lv_emgno.setVisibility(View.VISIBLE);

                String emerNum = jsonObject.getString("emergency_contact");

                SpannableString emerSpan = new SpannableString(emerNum);
                spannableString.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                StringBuilder emerBuilder = new StringBuilder(emerSpan);
                emerBuilder.replace(startIndex, endIndex, replacementText);
                String emerFinalTxt = emerBuilder.toString();

                holder.text_emgno.setText(emerFinalTxt);
            } else {
                holder.lv_emgno.setVisibility(View.INVISIBLE);
            }

            long createdAtMillis = jsonObject.optLong("created_at", 0);

            if (createdAtMillis != 0) {
                String createdAtTime = Common.get24hTimeFromMillis(createdAtMillis);
                holder.timeTxtView.setVisibility(View.VISIBLE);
                holder.timeTxtView.setText(createdAtTime);
            } else {
                holder.timeTxtView.setVisibility(View.GONE);
            }

            holder.text_mno.setOnClickListener(v ->{
                try {
                    Common.callNumber(context, jsonObject.getString("phone"));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            });

            holder.frame_lv.setOnLongClickListener(v ->{
                Common.copyMobileNumber(context, originalNum);
                return true;
            });

            holder.text_emgno.setOnClickListener(v ->{
                try {
                    Common.callNumber(context, jsonObject.getString("emergency_contact"));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        holder.lv_main_delivered.setVisibility(View.GONE);
        holder.lv_main.setVisibility(View.VISIBLE);

        holder.frame_lv.setOnClickListener(v ->{
            try {
                clickListener.onItemClick(v, jsonArray.getJSONObject(position));
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        });
    }

    class MyViewHolder extends RecyclerView.ViewHolder {

        TextView img_delete, img_edit;
        ImageView img_main;
        FrameLayout frame_lv;
        private TextView text_name, text_rason;
        private TextView text_fname, text_yob;
        private TextView text_gender;
        private TextView text_mno;
        private TextView text_address;
        private TextView text_stats;
        private TextView timeTxtView;
        private final TextView text_emgno;
        LinearLayout lv_main, lv_emgno, lv_main_delivered;
        TextView img_1, img_2;
        private final LinearLayout rootLyt;
        private final TextView tvCounter;
        CardView mainCardView;


        MyViewHolder(View itemView) {
            super(itemView);

            text_rason = itemView.findViewById(R.id.text_rason);
            timeTxtView = itemView.findViewById(R.id.timeTxtView);
            mainCardView = itemView.findViewById(R.id.mainCardView);
            img_2 = itemView.findViewById(R.id.img_2);
            img_1 = itemView.findViewById(R.id.img_1);
            lv_main_delivered = itemView.findViewById(R.id.lv_main_delivered);
            frame_lv = itemView.findViewById(R.id.frame_lv);
            text_emgno = itemView.findViewById(R.id.text_emgno);
            lv_emgno = itemView.findViewById(R.id.lv_emgno);
            lv_main = itemView.findViewById(R.id.lv_main);
            img_delete = itemView.findViewById(R.id.img_delete);
            img_edit = itemView.findViewById(R.id.img_edit);
            img_main = itemView.findViewById(R.id.img_main);
            text_name = (TextView) itemView.findViewById(R.id.text_name);
            text_fname = (TextView) itemView.findViewById(R.id.text_fname);
            text_yob = (TextView) itemView.findViewById(R.id.text_yob);
            text_gender = (TextView) itemView.findViewById(R.id.text_gender);
            text_mno = (TextView) itemView.findViewById(R.id.text_mno);
            text_address = (TextView) itemView.findViewById(R.id.text_address);
            text_stats = (TextView) itemView.findViewById(R.id.text_stats);
            rootLyt = itemView.findViewById(R.id.root_lyt);
            tvCounter = itemView.findViewById(R.id.tv_counter);
        }
    }
}
