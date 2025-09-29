package com.md;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

public class MarkdownAdapter extends RecyclerView.Adapter<MarkdownAdapter.ViewHolder> {
  WeakReference<MDEventEmitter> eventEmitter;
  private OnClickListener onClickListener;

  public MarkdownAdapter(MDEventEmitter eventEmitter) {
    this.eventEmitter = new WeakReference<>(eventEmitter);
  }
  ArrayList<String> msgIds = new ArrayList<>();
  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    return new ViewHolder(new MarkdownView(parent.getContext(), eventEmitter));
  }

  @Override
  public int getItemViewType(int position) {
    return super.getItemViewType(position);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    holder.getMdView().setMsgId(msgIds.get(position));
  }

  public void setOnClickListener(OnClickListener onClickListener) {
    this.onClickListener = onClickListener;
  }

  public interface OnClickListener {
    void onClick(int position);
  }

  @Override
  public int getItemCount() {
    return msgIds.size();
  }

  public static class ViewHolder extends RecyclerView.ViewHolder {
    private final MarkdownView mdView;

    public ViewHolder(View view) {
      super(view);
      mdView = (MarkdownView) view;
    }

    public MarkdownView getMdView() {
      return mdView;
    }
  }

}
