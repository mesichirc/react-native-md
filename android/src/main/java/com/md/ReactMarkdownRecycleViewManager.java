package com.md;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReadableArray;
import com.facebook.react.common.MapBuilder;
import com.facebook.react.uimanager.SimpleViewManager;
import com.facebook.react.uimanager.ThemedReactContext;
import com.facebook.react.uimanager.annotations.ReactProp;

import java.util.ArrayList;
import java.util.Map;

public class ReactMarkdownRecycleViewManager extends SimpleViewManager<MarkdownRecyclerView> {
  public static final String REACT_CLASS = "RCTMarkdownRecyclerView";
  ReactApplicationContext ctx;
  public ReactMarkdownRecycleViewManager(ReactApplicationContext reactContext) {
    ctx = reactContext;
  }

  @NonNull
  @Override
  public String getName() {
    return REACT_CLASS;
  }

  @ReactProp(name = "ids")
  public void setIds(MarkdownRecyclerView view, @NonNull ReadableArray idsArray) {
    int size = idsArray.size();
    if (size == 0) {
      return;
    }
    ArrayList<String> ids = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      ids.add(i, idsArray.getString(i));
    }
    view.setIds(ids);
  }

  @Nullable
  @Override
  public Map getExportedCustomBubblingEventTypeConstants() {
    return MapBuilder.builder().put(
      "handleUrl",
      MapBuilder.of(
        "phasedRegistrationNames",
        MapBuilder.of("bubbled", "onHandleUrl")
      )
    ).put(
      "handleFile",
      MapBuilder.of(
        "phasedRegistrationNames",
        MapBuilder.of("bubbled", "onHandleFile")
      )
    ).put(
            "fetchMore",
            MapBuilder.of(
                    "phasedRegistrationNames",
                    MapBuilder.of("bubbled", "fetchMore")
            )
    ).build();
  }

  @NonNull
  @Override
  protected MarkdownRecyclerView createViewInstance(@NonNull ThemedReactContext themedReactContext) {
    return new MarkdownRecyclerView(themedReactContext);
  }
}
