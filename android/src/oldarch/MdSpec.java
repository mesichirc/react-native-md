package com.md;

import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReadableArray;
import com.facebook.react.bridge.ReadableMap;

abstract class MdSpec extends ReactContextBaseJavaModule {
  MdSpec(ReactApplicationContext context) {
    super(context);
  }

  public abstract void setTheme(ReadableMap themeMap, Promise promise);
  public abstract void parse(String id, String avatar, String title, String src, Promise promise);
  public abstract void batchParse(ReadableArray msgObjs, Promise promise);
  public abstract void free(String id, Promise promise);
  public abstract void batchParseAndMeasure(ReadableArray msgObjs, double width, Promise promise);

}
