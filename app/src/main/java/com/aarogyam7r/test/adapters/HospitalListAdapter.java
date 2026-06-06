package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.helpers.Common;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.klinker.android.link_builder.Link;
import com.klinker.android.link_builder.LinkBuilder;
import com.klinker.android.link_builder.TouchableMovementMethod;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HospitalListAdapter extends RecyclerView.Adapter<HospitalListAdapter.MyViewHolder> {

    private Context context;
    JSONArray jsonArray;

    public HospitalListAdapter(Context context, JSONArray jsonArray) {
        this.context = context;
        this.jsonArray = jsonArray;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.list_hospital_item, parent, false);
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

            if (jsonObject.getString("category").equals("Hospital")) {
                Glide.with(context).load(context.getResources().getDrawable(R.drawable.hospital_icon)).apply(new RequestOptions().override(100, 100)).placeholder(R.color.grey_light).into(holder.imageView);
            } else if (jsonObject.getString("category").equals("Pathology Lab") || jsonObject.getString("category").equals("Diagnostic Centre")) {
                Glide.with(context).load(context.getResources().getDrawable(R.drawable.pathology_icon)).apply(new RequestOptions().override(100, 100)).placeholder(R.color.grey_light).into(holder.imageView);
            } else if (jsonObject.getString("category").equals("Medical")) {
                Glide.with(context).load(context.getResources().getDrawable(R.drawable.medial_icon)).apply(new RequestOptions().override(100, 100)).placeholder(R.color.grey_light).into(holder.imageView);
            }

            holder.categoryTxtView.setText(jsonObject.getString("category"));

            holder.uidTxtView.setText(jsonObject.getString("uid"));
            holder.entityNameTxtView.setText(jsonObject.getString("entity_name"));
            holder.addressTxtView.setText(jsonObject.getString("address") + ", " + jsonObject.getString("pincode"));
            holder.cityDistStateTxtView.setText(jsonObject.getString("city") + ", " + jsonObject.getString("district") + ", " + jsonObject.getString("state"));
            String mNo = "";
            String telNo = "";
            if (jsonObject.getString("mobile_no").equals("")) {
                telNo = jsonObject.getString("tel_no");
                holder.numberTxtView.setText("Tel No : " + jsonObject.getString("tel_no"));
            } else if (jsonObject.getString("tel_no").equals("")) {
                mNo = jsonObject.getString("mobile_no");
                holder.numberTxtView.setText(jsonObject.getString("mobile_no"));
            } else {
                telNo = jsonObject.getString("tel_no");
                mNo = jsonObject.getString("mobile_no");
                holder.numberTxtView.setText(jsonObject.getString("mobile_no") + " Tel No. : " + jsonObject.getString("tel_no"));
            }

            List<Link> linkList = new ArrayList<>();

            Link link1 = new Link(telNo)
                    .setTextColor(ContextCompat.getColor(context, R.color.orange))
                    .setUnderlined(false)
                    .setOnClickListener(clickedText -> {
                        Common.callNumber(context, clickedText);
                    });

            Link link2 = new Link(mNo)
                    .setTextColor(ContextCompat.getColor(context, R.color.orange))
                    .setUnderlined(false)
                    .setOnClickListener(clickedText -> {
                        Common.callNumber(context, clickedText);
                    });

            linkList.add(link1);
            linkList.add(link2);

            CharSequence sequence = LinkBuilder.from(context, holder.numberTxtView.getText().toString())
                    .addLinks(linkList)
                    .build();
            holder.numberTxtView.setText(sequence);
            holder.numberTxtView.setMovementMethod(TouchableMovementMethod.getInstance());

            holder.ipdDiscountTxtView.setText(jsonObject.getString("discount_ipd").equals("") ? "" : "IPD : " + jsonObject.getString("discount_ipd") + "%");
            holder.ipdDiscountTxtView.setVisibility(jsonObject.getString("discount_ipd").equals("0") ? View.GONE : View.VISIBLE);

            holder.opdDiscountTxtView.setText(jsonObject.getString("discount_opd").equals("") ? "" : "OPD : " + jsonObject.getString("discount_opd") + "%");
            holder.opdDiscountTxtView.setVisibility(jsonObject.getString("discount_opd").equals("0") ? View.GONE : View.VISIBLE);

            holder.medicineDiscountTxtView.setText(jsonObject.getString("discount_medicine").equals("") ? "" : "Medicine : " + jsonObject.getString("discount_medicine") + "%");
            holder.medicineDiscountTxtView.setVisibility(jsonObject.getString("discount_medicine").equals("0") ? View.GONE : View.VISIBLE);

            holder.diagnosticDiscountTxtView.setText(jsonObject.getString("discount_diagnostic").equals("") ? "" : "Diagnostic : " + jsonObject.getString("discount_diagnostic") + "%");
            holder.diagnosticDiscountTxtView.setVisibility(jsonObject.getString("discount_diagnostic").equals("0") ? View.GONE : View.VISIBLE);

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

        TextView categoryTxtView, uidTxtView;
        TextView entityNameTxtView, addressTxtView, cityDistStateTxtView, numberTxtView;
        TextView ipdDiscountTxtView, opdDiscountTxtView, medicineDiscountTxtView, diagnosticDiscountTxtView;
        ImageView imageView;

        MyViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            categoryTxtView = itemView.findViewById(R.id.categoryTxtView);
            uidTxtView = itemView.findViewById(R.id.uidTxtView);
            entityNameTxtView = itemView.findViewById(R.id.entityNameTxtView);
            addressTxtView = itemView.findViewById(R.id.addressTxtView);
            cityDistStateTxtView = itemView.findViewById(R.id.cityDistStateTxtView);
            numberTxtView = itemView.findViewById(R.id.numberTxtView);
            ipdDiscountTxtView = itemView.findViewById(R.id.ipdDiscountTxtView);
            opdDiscountTxtView = itemView.findViewById(R.id.opdDiscountTxtView);
            medicineDiscountTxtView = itemView.findViewById(R.id.medicineDiscountTxtView);
            diagnosticDiscountTxtView = itemView.findViewById(R.id.diagnosticDiscountTxtView);
        }
    }
}
