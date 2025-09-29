package com.md;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.react.bridge.Arguments;
import com.facebook.react.bridge.ReactContext;
import com.facebook.react.bridge.WritableMap;
import com.facebook.react.uimanager.events.RCTEventEmitter;

import java.util.ArrayList;
import java.util.Objects;
import java.util.logging.Handler;

public class MarkdownRecyclerView extends RecyclerView implements MDEventEmitter {
  static Drawable shaderDrawable = new ColorDrawable(Color.BLACK);
  private EndlessRecyclerViewScrollListener scrollListener;

  public MarkdownRecyclerView(Context context) {
    super(context);
    LinearLayoutManager linearLayoutManager = new LinearLayoutManager(context);
    linearLayoutManager.setReverseLayout(true);
    setAdapter(new MarkdownAdapter(this) {
      @Override
      public void setOnClickListener(OnClickListener onClickListener) {
        super.setOnClickListener(onClickListener);
      }
    });
    setLayoutManager(linearLayoutManager);
    addItemDecoration(new MDDivider());
    scrollListener = new EndlessRecyclerViewScrollListener(linearLayoutManager, EndlessRecyclerViewScrollListener.LoadOnScrollDirection.BOTTOM) {
      @Override
      public void onLoadMore(int page, int totalItemsCount) {
        fetchMore();
      }
    };
    addOnScrollListener(scrollListener);
  }
  public void setIds(ArrayList<String> ids) {
    MarkdownAdapter adapter = (MarkdownAdapter) this.getAdapter();
    assert adapter != null;
    adapter.msgIds = ids;

    adapter.notifyDataSetChanged();
  }


  @Override
  public void handleUrl(String url) {
    WritableMap event = Arguments.createMap();
    event.putString("url", url);
    ReactContext reactContext = (ReactContext)getContext();
    reactContext.getJSModule(RCTEventEmitter.class)
      .receiveEvent(getId(), "handleUrl", event);
  }

  @Override
  public void handlePress(Integer position) {
    WritableMap event = Arguments.createMap();
    event.putInt("index", position);
    ReactContext reactContext = (ReactContext)getContext();
    reactContext.getJSModule(RCTEventEmitter.class)
            .receiveEvent(getId(), "onPressItem", event);
  }

  @Override
  public void fetchMore() {
    ReactContext reactContext = (ReactContext)getContext();
    reactContext.getJSModule(RCTEventEmitter.class)
            .receiveEvent(getId(), "fetchMore", null);

  }

  @Override
  public void handleFile(String id) {
    WritableMap event = Arguments.createMap();
    event.putString("id", id);
    ReactContext reactContext = (ReactContext)getContext();
    reactContext.getJSModule(RCTEventEmitter.class)
      .receiveEvent(getId(), "handleFile", event);
  }
}
