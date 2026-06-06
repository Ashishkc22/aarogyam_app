package com.aarogyam7r.test.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.aarogyam7r.test.R;
import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class GridViewImagesListAdapter extends BaseAdapter {

    public interface ItemClickListener {
        void onItemClick(int position, View v, String fileType);
    }

    Context context;
    private ItemClickListener mClickListener;
    ArrayList<String> fileUrls;

    public GridViewImagesListAdapter(Context context, ArrayList<String> fileUrls, ItemClickListener itemClickListener) {
        this.context = context;
        this.fileUrls = fileUrls;
        this.mClickListener = itemClickListener;
    }

    @Override
    public int getCount() {
        return fileUrls.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @SuppressLint("InflateParams")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        convertView = LayoutInflater.from(context).inflate(R.layout.grid_photo_video_item, null);
        ImageView imageView = convertView.findViewById(R.id.imageView);

        Glide.with(context.getApplicationContext()).load(fileUrls.get(position)).into(imageView);

        imageView.setOnClickListener(v ->{
            mClickListener.onItemClick(position, v, fileUrls.get(position));
        });

        return convertView;
    }
}
