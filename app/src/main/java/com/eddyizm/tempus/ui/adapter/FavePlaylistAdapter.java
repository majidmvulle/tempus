package com.eddyizm.tempus.ui.adapter;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eddyizm.tempus.R;
import com.eddyizm.tempus.databinding.ItemHomeFavePlaylistBinding;
import com.eddyizm.tempus.glide.CustomGlideRequest;
import com.eddyizm.tempus.interfaces.ClickCallback;
import com.eddyizm.tempus.subsonic.models.Playlist;
import com.eddyizm.tempus.util.Constants;
import com.eddyizm.tempus.util.MusicUtil;
import com.eddyizm.tempus.util.TileSizeManager;

import java.util.Collections;
import java.util.List;

public class FavePlaylistAdapter extends RecyclerView.Adapter<FavePlaylistAdapter.ViewHolder> {
    private final ClickCallback click;

    private List<Playlist> playlists;
    private int sizePx = 400;

    public FavePlaylistAdapter(ClickCallback click) {
        this.click = click;
        this.playlists = Collections.emptyList();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHomeFavePlaylistBinding view = ItemHomeFavePlaylistBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);

        TileSizeManager.getInstance().calculateTileSize(parent.getContext());
        sizePx = TileSizeManager.getInstance().getTileSizePx(parent.getContext());

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        ViewGroup.LayoutParams lp = holder.item.playlistCoverImageView.getLayoutParams();
        lp.width = sizePx;
        lp.height = sizePx;
        holder.item.playlistCoverImageView.setLayoutParams(lp);

        Playlist playlist = playlists.get(position);

        holder.item.playlistNameLabel.setText(playlist.getName());
        holder.item.playlistCommentLabel.setText(TextUtils.isEmpty(playlist.getComment())
                ? holder.itemView.getContext().getString(R.string.playlist_counted_tracks, playlist.getSongCount(), MusicUtil.getReadableDurationString(playlist.getDuration(), false))
                : playlist.getComment());

        CustomGlideRequest.Builder
                .from(holder.itemView.getContext(), playlist.getCoverArtId(), CustomGlideRequest.ResourceType.Playlist)
                .build()
                .into(holder.item.playlistCoverImageView);
    }

    @Override
    public int getItemCount() {
        return playlists.size();
    }

    public void setItems(List<Playlist> playlists) {
        this.playlists = playlists;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ItemHomeFavePlaylistBinding item;

        ViewHolder(ItemHomeFavePlaylistBinding item) {
            super(item.getRoot());

            this.item = item;

            itemView.setOnClickListener(v -> click.onPlaylistClick(playlistBundle()));
            itemView.setOnLongClickListener(v -> {
                click.onPlaylistLongClick(playlistBundle());
                return true;
            });
        }

        private Bundle playlistBundle() {
            Bundle bundle = new Bundle();
            bundle.putParcelable(Constants.PLAYLIST_OBJECT, playlists.get(getBindingAdapterPosition()));
            return bundle;
        }
    }
}
