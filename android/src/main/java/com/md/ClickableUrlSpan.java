package com.md;

import android.graphics.Color;
import android.os.Parcel;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

public class ClickableUrlSpan extends ClickableSpan implements OnPressCallback {
  public ClickableUrlSpan(String url, MDTheme theme) {
    super();
    this.url = url;
    this.theme = theme;
  }
  MDTheme theme;
  String url;
  @Override
  public void invoke(View view) {
    onClick(view);
  }

  @Override
  public void updateDrawState(@NonNull TextPaint ds) {
    super.updateDrawState(ds);
    ds.setColor(theme.linkColor);
  }

  @Override
  public void onClick(@NonNull View view) {

  }
}
