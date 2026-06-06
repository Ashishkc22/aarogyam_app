package com.aarogyam7r.test.adapters;

import android.content.Context;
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

public class DeliveredCardsListAdapter extends RecyclerView.Adapter<DeliveredCardsListAdapter.MyViewHolder> {

    private Context context;
    String flag;
    JSONArray jsonArray;

    public DeliveredCardsListAdapter(Context context, JSONArray jsonArray) {
        this.context = context;
        this.jsonArray = jsonArray;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.list_delivered_card_item, parent, false);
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

            holder.text_gender.setText(jsonObject.getString("gender"));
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
            holder.text_mno.setText(jsonObject.getString("phone"));
            holder.text_address.setText(jsonObject.getString("address"));

            holder.text_stats.setText(jsonObject.getString("status"));

            holder.lv_emgno.setVisibility(View.INVISIBLE);

            holder.text_mno.setOnClickListener(v ->{
                Common.callNumber(context, holder.text_mno.getText().toString());
            });

            holder.text_emgno.setOnClickListener(v ->{
                Common.callNumber(context, holder.text_emgno.getText().toString());
            });

//            if (!jsonObject.getString("emergency_contact").equals("") && !jsonObject.getString("emergency_contact").equals("null")) {
//                holder.lv_emgno.setVisibility(View.VISIBLE);
//                holder.text_emgno.setText(jsonObject.getString("emergency_contact"));
//            } else {
//                holder.lv_emgno.setVisibility(View.GONE);
//            }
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
        LinearLayout lv_main, lv_emgno, lv_main_delivered;
        TextView img_1, img_2;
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
        }
    }
}
