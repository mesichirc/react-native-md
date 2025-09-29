package com.md;

import android.text.SpannableStringBuilder;
import android.text.StaticLayout;
import android.text.TextPaint;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
public class Msg {
  @Nullable
  public ArrayList<MetadataItem.Img> imgs = null;
  @Nullable
  public MetadataItem.File[] files = null;
  public final String id;
  public final String[] strings;
  public final ByteBuffer buf;
  public String avatar;
  public String title = "";
  public String type = "";
  public Integer replyCount = null;
  private ArrayList<MDList> lists = null;
  ArrayList<AsyncDrawableSpan> drawables = null;

  public static TextPaint sharedPaint = new TextPaint();

  void addDrawable(AsyncDrawableSpan s) {
    if (this.drawables == null) {
      this.drawables = new ArrayList<>();
    }
    this.drawables.add(s);
  }

  void addList(MDList list) {
    if (lists == null) {
      lists = new ArrayList<>(2);
    }
    lists.add(list);
  }

  void removeLastList() {
    if (lists != null && lists.size() > 0) {
      lists.remove(lists.size() - 1);
    }
  }

  int getListOffset() {
    if (lists == null || lists.size() == 0) {
      return 0;
    }
    return (lists.size() - 1);
  }

  MDList getLastList() {
    if (lists == null || lists.size() == 0) {
      return null;
    }
    return lists.get(lists.size() - 1);
  }

  @Nullable
  StaticLayout layout = null;
  @NonNull
  SpannableStringBuilder sb = new SpannableStringBuilder();
  int offset = 0;
  String print() {
    StringBuilder strB = new StringBuilder();
    strB.append("id = ");
    strB.append(id);
    strB.append(" OFFSET = ");
    strB.append(offset);
    strB.append(" Layout = ");
    if (layout != null) {
      strB.append("w = ");
      strB.append(layout.getWidth());
      strB.append(" h = ");
      strB.append(layout.getHeight());
    } else {
      strB.append("null");
    }
    strB.append("StringBuilder = ");
    strB.append(sb);
    return strB.toString();
  }
  public final ArrayList<MDSpan> spans = new ArrayList<>();
  public static Map<String, Msg> msgs = new HashMap<>();

  public Msg(String id, String[] strings, ByteBuffer buf) {
    this.id = id;
    this.strings = strings;
    this.buf = buf;
    this.avatar = "";
  }
}
