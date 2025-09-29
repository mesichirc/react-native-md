package com.md;

import static com.md.Msg.sharedPaint;

import android.annotation.SuppressLint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.DisplayMetrics;
import android.util.Log;

import androidx.annotation.NonNull;

import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactMethod;
import com.facebook.react.bridge.ReadableArray;
import com.facebook.react.bridge.ReadableMap;
import com.facebook.react.bridge.WritableMap;
import com.facebook.react.bridge.WritableNativeMap;

import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public class MdModule extends com.md.MdSpec {

  public static final String NAME = "Md";
  private final ExecutorService executor = new ScheduledThreadPoolExecutor(5);

  MdModule(ReactApplicationContext context) {
    super(context);
  }

  @Override
  @NonNull
  public String getName() {
    return NAME;
  }

  static {
    System.loadLibrary("react-native-md");
  }

  public static native void nativeParse(String id, String src);
  public static native void nativeFree(ByteBuffer buf);

  public static void addMsg(String id, String[] strings, ByteBuffer buf) {
    Msg.msgs.put(id, new Msg(id, strings, buf));
  }

  @ReactMethod
  public void setTheme(ReadableMap themeMap, Promise promise) {
    MDTheme.Builder builder = new MDTheme.Builder();
    if (themeMap.hasKey("h1")) {
      builder.setH1(themeMap.getInt("h1"));
    }
    if (themeMap.hasKey("h2")) {
      builder.setH2(themeMap.getInt("h2"));
    }
    if (themeMap.hasKey("h3")) {
      builder.setH3(themeMap.getInt("h3"));
    }
    if (themeMap.hasKey("h4")) {
      builder.setH4(themeMap.getInt("h4"));
    }
    if (themeMap.hasKey("h5")) {
      builder.setH5(themeMap.getInt("h5"));
    }
    if (themeMap.hasKey("h6")) {
      builder.setH6(themeMap.getInt("h6"));
    }
    if (themeMap.hasKey("quoteColor")) {
      builder.setQuoteColor(themeMap.getInt("quoteColor"));
    }
    if (themeMap.hasKey("gapWidth")) {
      builder.setGapWidth(themeMap.getInt("gapWidth"));
    }
    if (themeMap.hasKey("textSize")) {
      builder.setTextSize(themeMap.getInt("textSize"));
    }
    if (themeMap.hasKey("textTypeface")) {
      Typeface tp = Typeface.create(themeMap.getString("textTypeface"), Typeface.NORMAL);
      builder.setTextTypeface(tp);
    }
    if (themeMap.hasKey("codeTypeface")) {
      Typeface tp = Typeface.create(themeMap.getString("codeTypeface"), Typeface.NORMAL);
      builder.setCodeTypeface(tp);
    }
    if (themeMap.hasKey("codePadding")) {
      builder.setCodePadding(themeMap.getInt("codePadding"));
    }
    if (themeMap.hasKey("codeBgColor")) {
      builder.setCodeBgColor(themeMap.getInt("codeBgColor"));
    }
    if (themeMap.hasKey("codeColor")) {
      builder.setCodeColor(themeMap.getInt("codeColor"));
    }
    if (themeMap.hasKey("listItemColor")) {
      builder.setListItemColor(themeMap.getInt("listItemColor"));
    }
    if (themeMap.hasKey("linkColor")) {
      builder.setLinkColor(themeMap.getInt("linkColor"));
    }
    if (themeMap.hasKey("blockMargin")) {
      builder.setBlockMargin(themeMap.getInt("blockMargin"));
    }
    if (themeMap.hasKey("textColor")) {
      builder.setTextColor(themeMap.getInt("textColor"));
    }
    if (themeMap.hasKey("itemBgColor")) {
      builder.setItemBgColor(themeMap.getInt("itemBgColor"));
    }
    if (themeMap.hasKey("itemSeparatorColor")) {
      builder.setItemSeparatorColor(themeMap.getInt("itemSeparatorColor"));
    }
    if (themeMap.hasKey("itemSeparatorHeight")) {
      builder.setItemSeparatorHeight(themeMap.getInt("itemSeparatorHeight"));
    }
    MDTheme.instance = builder.build();

    promise.resolve(null);
  }

  @ReactMethod
  public void free(String id, Promise promise) {
    Msg msg = Msg.msgs.get(id);
    if (msg != null) {
      ByteBuffer buf = msg.buf;
      Msg.msgs.remove(id);
      nativeFree(buf);
    }
    promise.resolve(null);
  }

  private void parseMeta(ReadableMap msgMap, Msg msg) {
    if (msgMap.hasKey("imgs")) {
      ReadableArray imgsMaps = msgMap.getArray("imgs");
      if (imgsMaps != null) {
        msg.imgs = new ArrayList<>();
        for (int i = 0; i < imgsMaps.size(); i++) {
          ReadableMap imgMap = imgsMaps.getMap(i);
          msg.imgs.add(new MetadataItem.Img(
            imgMap.getString("url"),
            imgMap.getInt("width"),
            imgMap.getInt("height")
          ));
        }
      }
      ReadableArray filesMaps = msgMap.getArray("files");
      if (filesMaps != null) {
        msg.files = new MetadataItem.File[filesMaps.size()];
        for (int i = 0; i < msg.files.length; i++) {
          ReadableMap imgMap = filesMaps.getMap(i);
          msg.files[i] = new MetadataItem.File(
            imgMap.getString("id")
          );
        }
      }
    }
  }

  @SuppressLint("LongLogTag")
  @ReactMethod
  public void batchParseAndMeasure(ReadableArray msgObjs, double width, Promise promise) {
    if (msgObjs.size() == 0) {
      promise.resolve(null);
      return;
    }

    executor.execute(() -> {
      int size = msgObjs.size();
      try {
        WritableMap resultData = new WritableNativeMap();
        Map<String, Integer> a = new HashMap<String, Integer>();
        for (int i = 0; i < size; i++) {
          ReadableMap msgMap = msgObjs.getMap(i);
          String id = msgMap.getString("id");
          String avatar = msgMap.getString("avatar");
          String title = msgMap.getString("title");
          String src = msgMap.getString("src");
          boolean hasReplyCount = msgMap.hasKey("replyCount");
          int replyCount = 0;
          if (hasReplyCount) {
            replyCount = msgMap.getInt("replyCount");
          }
          String type = msgMap.getString("type");
          nativeParse(id, src);
          Msg msg = Objects.requireNonNull(Msg.msgs.get(id));
          msg.avatar = avatar;
          msg.title = title;
          msg.type = type;
          msg.replyCount = replyCount;
          parseMeta(msgMap, msg);
          if (Objects.equals(msg.type, "MSG_TYPE")) {
            MDParser.parse(msg, (int) (width * (1.0 - 0.2)));
          } else {
            MDParser.parse(msg, (int) (width * 0.9));
          }

          resultData.putInt(id, msg.layout.getHeight());

        }
        promise.resolve(resultData);
      } catch (Throwable e) {
        promise.reject(e);
      }
    });
  }
  @ReactMethod
  public void batchParse(ReadableArray msgObjs, Promise promise) {
    if (msgObjs.size() == 0) {
      promise.resolve(null);
      return;
    }

    executor.execute(() -> {
      int size = msgObjs.size();
      try {
        for (int i = 0; i < size; i++) {
          ReadableMap msgMap = msgObjs.getMap(i);
          String id = msgMap.getString("id");
          String avatar = msgMap.getString("avatar");
          String title = msgMap.getString("title");
          String src = msgMap.getString("src");
          String type = msgMap.getString("type");
          nativeParse(id, src);
          Msg msg = Objects.requireNonNull(Msg.msgs.get(id));
          msg.avatar = avatar;
          msg.title = title;
          msg.type = type;
          parseMeta(msgMap, msg);
        }
        promise.resolve(null);
      } catch (Throwable e) {
        promise.reject(e);
      }
    });
  }

  @ReactMethod
  public void parse(String id, String avatar, String title, String src, Promise promise) {
    executor.execute(() -> {
      nativeParse(id, src);
      promise.resolve(null);
      Msg msg = Objects.requireNonNull(Msg.msgs.get(id));
      msg.avatar = avatar;
      msg.title = title;
    });

  }
}
