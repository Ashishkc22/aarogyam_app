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
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.helpers.Common;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OtherCardsListAdapter extends RecyclerView.Adapter<OtherCardsListAdapter.MyViewHolder> {

    private Context context;
    String flag;
    JSONArray jsonArray;
    ItemClickListener listener;

    public OtherCardsListAdapter(Context context, JSONArray jsonArray, ItemClickListener listener) {
        this.context = context;
        this.jsonArray = jsonArray;
        this.listener = listener;
    }

    public interface ItemClickListener {
        void onItemClick(View v, int position, String cardId, JSONObject jsonObject);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.list_other_card_item, parent, false);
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

            holder.img_2.setOnClickListener(v ->{
                try {
                    listener.onItemClick(v, position, jsonObject.getString("_id"), jsonArray.getJSONObject(position));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            });

            if (jsonObject.getString("status").equals("DISCARDED")) {
                holder.lv_reason.setVisibility(View.VISIBLE);
                holder.lv_main_delivered.setVisibility(View.GONE);
                holder.reasonTextView.setText(String.format("(%s)", jsonObject.getString("discard_reason")));
            } else if (jsonObject.getString("status").equals("UNDELIVERED")) {
                holder.lv_reason.setVisibility(View.GONE);
                holder.lv_main_delivered.setVisibility(View.VISIBLE);
            }
//            holder.text_stats.setText(jsonObject.getString("status"));

            if (!jsonObject.getString("emergency_contact").equals("") && !jsonObject.getString("emergency_contact").equals("null")) {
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

            holder.text_mno.setOnClickListener(v ->{
                try {
                    Common.callNumber(context, jsonObject.getString("phone"));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            });

            holder.text_emgno.setOnClickListener(v ->{
                try {
                    Common.callNumber(context, jsonObject.getString("emergency_contact"));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            });

            holder.frame_lv.setOnClickListener(v ->{
                try {
                    if (jsonObject.getString("status").equals("DISCARDED")) {
                        listener.onItemClick(v, position, jsonObject.getString("_id"), jsonArray.getJSONObject(position));
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            });

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

//        if (mDataList.get(position).getStatus().toLowerCase().equals("incomplete")) {
//
//            holder.img_delete.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    dbHandler.deleteCourse(mDataList.get(position).getDbUniqueId());
//
//                    final ProgressDialog progressDialog = new ProgressDialog(context);
//                    progressDialog.setMessage("Delete Card...");
//                    progressDialog.setCancelable(false);
//                    progressDialog.show();
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            mDataList.remove(position);
//                            notifyDataSetChanged();
//
//                            CardsFragmentNew.text_incmplt.setText(mDataList.size() + "");
//                            progressDialog.dismiss();
//                        }
//                    }, 1000);
//                }
//            });
//
//            holder.rootLyt.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    Utils.isDataAdd = false;
//                    Intent i = new Intent(context, EditCardActivity.class);
//                    i.putExtra("position", position);
//                    i.putExtra("Cards", (Serializable) mDataList);
//                    context.startActivity(i);
//
//
//                }
//            });
//        }
//
//        if (mDataList.get(position).getStatus().toLowerCase().equals("submitted")) {
//            holder.lv_main_delivered.setVisibility(View.VISIBLE);
//            //submitted
//        }
//
//        if (mDataList.get(position).getStatus().toLowerCase().equals("undelivered")) {
//            //undelived
//            holder.lv_main_delivered.setVisibility(View.VISIBLE);
//            holder.img_1.setVisibility(View.GONE);
//
//        }
//
//        if (mDataList.get(position).getStatus().equalsIgnoreCase("delivered") ||
//                mDataList.get(position).getStatus().equalsIgnoreCase("discarded") ||
//                flag.equals("0")) {
//            holder.lv_main_delivered.setVisibility(View.GONE);
//        } else {
//            holder.lv_main_delivered.setVisibility(View.VISIBLE);
//        }
//
//        holder.img_1.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                //UnDelivered
//                Apicallstatus(position, "UNDELIVERED");
//
//            }
//        });
//
//        holder.img_2.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                //Delivered
//                Apicallstatus(position, "DELIVERED");
//            }
//        });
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
        private final TextView text_emgno;
        LinearLayout lv_main, lv_emgno, lv_main_delivered, lv_reason;
        TextView img_1, img_2, reasonTextView;
        private final LinearLayout rootLyt;
        private final TextView tvCounter;


        MyViewHolder(View itemView) {
            super(itemView);

            text_rason = itemView.findViewById(R.id.text_rason);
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
            reasonTextView = itemView.findViewById(R.id.reasonTextView);
            lv_reason = itemView.findViewById(R.id.lv_reason);
        }
    }
}
