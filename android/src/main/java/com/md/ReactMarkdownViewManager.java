package com.md;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.common.MapBuilder;
import com.facebook.react.uimanager.ThemedReactContext;
import com.facebook.react.uimanager.annotations.ReactProp;
import com.facebook.react.views.view.ReactViewGroup;
import com.facebook.react.views.view.ReactViewManager;

import java.lang.ref.WeakReference;
import java.util.Map;

public class ReactMarkdownViewManager extends ReactViewManager {
  public static final String REACT_CLASS = "RCTMarkdownView";
  ReactApplicationContext ctx;
//  MyShadowNode shadowNode;
  public ReactMarkdownViewManager(ReactApplicationContext reactContext) {
    ctx = reactContext;
  }

  @NonNull
  @Override
  public String getName() {
    return REACT_CLASS;
  }


  @ReactProp(name = "id")
  public void setId(MarkdownView view, @NonNull String id) {
    view.setMsgId(id);
  }

//  @Override
//  public MyShadowNode createShadowNodeInstance() {
//    return new MyShadowNode(this);
//  }
//
//  @Override
//  public Class getShadowNodeClass() {
//    return MyShadowNode.class;
//  }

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
            "handlePress",
            MapBuilder.of(
                    "phasedRegistrationNames",
                    MapBuilder.of("bubbled", "handlePress")
            )
    ).build();
  }

  @NonNull
  @Override
  public ReactViewGroup createViewInstance(@NonNull ThemedReactContext themedReactContext) {
    return new MarkdownView(themedReactContext, new WeakReference<>(null));
  }
}
