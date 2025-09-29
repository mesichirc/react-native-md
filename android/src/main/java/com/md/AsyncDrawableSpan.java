package com.md;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.Browser;
import android.text.style.ReplacementSpan;
import android.util.Log;
import android.view.View;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

public class AsyncDrawableSpan extends ReplacementSpan implements OnPressCallback {
  private WeakReference<Drawable> mDrawableRef;
  @Override
  public int getSize(@NonNull Paint paint, CharSequence charSequence, int start, int end, @Nullable Paint.FontMetricsInt fm) {
    Drawable d = getCachedDrawable();
    Rect rect = d.getBounds();
    if (fm != null) {
      fm.ascent = -rect.bottom;
      fm.descent = 0;
      fm.top = fm.ascent;
      fm.bottom = 0;
    }
    return rect.right;
  }

//  final Rect bounds = new Rect(0, 0,0,0);
  final Rect bounds = new Rect();
  final String url;
  @Override
  public void draw(@NonNull Canvas canvas, CharSequence text,
                   @IntRange(from = 0) int start, @IntRange(from = 0) int end, float x,
                   int top, int y, int bottom, @NonNull Paint paint) {
    Drawable b = getCachedDrawable();
    canvas.save();
    int transY = top + (bottom - top) / 2 - b.getBounds().height() / 2;
    canvas.translate(x, transY);
    b.draw(canvas);
    canvas.restore();
    bounds.top = top;
    bounds.bottom = top + b.getBounds().height();
    bounds.right = (int)x + b.getBounds().width();
    bounds.left = (int)x;
  }

  private Drawable mDrawable;

  void setDrawable(Drawable drawable) {
    mDrawable = drawable;
    mDrawableRef = new WeakReference<>(drawable);
  }

  public AsyncDrawableSpan(Drawable drawable, String url) {
    mDrawable = drawable;
    this.url = url;
  }

  public Drawable getDrawable() {
    return mDrawable;
  }

  private Drawable getCachedDrawable() {
    WeakReference<Drawable> wr = mDrawableRef;
    Drawable d = null;
    if (wr != null) {
      d = wr.get();
    }
    if (d == null) {
      d = getDrawable();
      mDrawableRef = new WeakReference<>(d);
    }
    return d;
  }

  @Override
  public void invoke(View view) {
    Uri uri = Uri.parse(url);
    Context context = view.getContext();
    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
    intent.putExtra(Browser.EXTRA_APPLICATION_ID, context.getPackageName());
    try {
      context.startActivity(intent);
    } catch (ActivityNotFoundException e) {
      Log.w("AsyncDrawableSpan", "Activity was not found for intent, " + intent);
    }
  }
}
