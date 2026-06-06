package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;

import java.util.ArrayList;

public class DoctorsListAdapter extends RecyclerView.Adapter<DoctorsListAdapter.MyHolder> {

    Context context;
    private ItemClickListener mClickListener;
    ArrayList<String> nameList, specialList, experienceList, stayVisitList;
    String whichScreen;

    public DoctorsListAdapter(Context context, ArrayList<String> nameList, ArrayList<String> specialList, ArrayList<String> experienceList, ArrayList<String> stayVisitList, ItemClickListener itemClickListener) {
        this.context = context;
        this.nameList = nameList;
        this.specialList = specialList;
        this.experienceList = experienceList;
        this.stayVisitList = stayVisitList;
        this.mClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_dr_add_item, parent, false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        holder.drNameTxtView.setText(nameList.get(position));
        holder.drRoleTxtView.setText(specialList.get(position));
        holder.drExperienceTxtView.setText(experienceList.get(position));
        holder.drStayTxtView.setText(stayVisitList.get(position));

        holder.deleteBtn.setOnClickListener(v ->{
            mClickListener.onItemClick(position, v);
        });
    }

    @Override
    public int getItemCount() {
        return nameList.size();
    }

    public interface ItemClickListener {
        void onItemClick(int position, View v);
    }

    class MyHolder extends RecyclerView.ViewHolder {
        TextView drNameTxtView, drRoleTxtView, drExperienceTxtView, drStayTxtView;
        ImageView deleteBtn;

        public MyHolder(@NonNull View itemView) {
            super(itemView);
            drNameTxtView = itemView.findViewById(R.id.drNameTxtView);
            drRoleTxtView = itemView.findViewById(R.id.drRoleTxtView);
            drExperienceTxtView = itemView.findViewById(R.id.drExperienceTxtView);
            drStayTxtView = itemView.findViewById(R.id.drStayTxtView);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}
