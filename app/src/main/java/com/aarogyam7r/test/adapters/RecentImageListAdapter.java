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

import java.util.ArrayList;

public class RecentImageListAdapter extends RecyclerView.Adapter<RecentImageListAdapter.MyViewHolder>{

    private Context context;
    ArrayList<String> pathList;
    private ItemClickListener mClickListener;

    public RecentImageListAdapter(Context context, ArrayList<String> pathList, ItemClickListener clickListener) {
        this.pathList = pathList;
        this.context = context;
        this.mClickListener = clickListener;
    }

    public interface ItemClickListener {
        void onItemClick(int position, View v, String fileType);
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.grid_recent_photos_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return pathList.size();
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        Glide.with(context).load(pathList.get(position)).into(holder.imageView);

        holder.imageView.setOnClickListener(v ->{
            mClickListener.onItemClick(position, v, pathList.get(position));
        });

    }

    class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        MyViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
