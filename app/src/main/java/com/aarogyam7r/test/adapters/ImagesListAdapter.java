package com.aarogyam7r.test.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aarogyam7r.test.R;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class ImagesListAdapter extends RecyclerView.Adapter<ImagesListAdapter.MyHolder> {

    Context context;
    private ItemClickListener mClickListener;
    ArrayList<String> imageList;
    String whichScreen;

    public ImagesListAdapter(Context context, ArrayList<String> imageList, ItemClickListener itemClickListener) {
        this.context = context;
        this.imageList = imageList;
        this.mClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_photo_item, parent, false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        Glide.with(context).load(imageList.get(position)).into(holder.imageView);

        holder.removeImageBtn.setOnClickListener(v ->{
            mClickListener.onItemClick(position, v);
        });
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public interface ItemClickListener {
        void onItemClick(int position, View v);
    }

    class MyHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        MaterialCardView removeImageBtn;

        public MyHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            removeImageBtn = itemView.findViewById(R.id.removeImageBtn);
        }
    }
}
