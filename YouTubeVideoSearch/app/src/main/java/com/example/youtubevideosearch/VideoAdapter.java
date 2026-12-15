package com.example.youtubevideosearch;

import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private List<YouTubeResponse.VideoItem> videoList = new ArrayList<>();

    public void setVideos(List<YouTubeResponse.VideoItem> videos) {
        this.videoList = videos != null ? videos : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        YouTubeResponse.VideoItem item = videoList.get(position);
        YouTubeResponse.Snippet snippet = item.getSnippet();
        if (snippet == null) return;

        String title = snippet.getTitle() != null
                ? Html.fromHtml(snippet.getTitle(), Html.FROM_HTML_MODE_LEGACY).toString()
                : "";
        String desc = snippet.getDescription() != null && !snippet.getDescription().isEmpty()
                ? Html.fromHtml(snippet.getDescription(), Html.FROM_HTML_MODE_LEGACY).toString()
                : "No description available.";

        holder.tvTitle.setText(title);
        holder.tvChannel.setText(snippet.getChannelTitle());
        holder.tvDescription.setText(desc);

        String rawDate = snippet.getPublishedAt();
        if (rawDate != null && rawDate.length() >= 10) {
            holder.tvPublishTime.setText(rawDate.substring(0, 10));
        } else {
            holder.tvPublishTime.setText(rawDate);
        }

        String thumbUrl = null;
        if (snippet.getThumbnails() != null) {
            if (snippet.getThumbnails().getHigh() != null) {
                thumbUrl = snippet.getThumbnails().getHigh().getUrl();
            } else if (snippet.getThumbnails().getMedium() != null) {
                thumbUrl = snippet.getThumbnails().getMedium().getUrl();
            }
        }

        Glide.with(holder.itemView.getContext())
                .load(thumbUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.ivThumbnail);
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvTitle, tvChannel, tvPublishTime, tvDescription;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvPublishTime = itemView.findViewById(R.id.tvPublishTime);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}