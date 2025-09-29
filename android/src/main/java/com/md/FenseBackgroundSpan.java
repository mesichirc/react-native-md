package com.md;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.style.BackgroundColorSpan;
import android.text.style.LineBackgroundSpan;
import android.text.style.ReplacementSpan;
import android.util.Log;
import android.util.TypedValue;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class FenseBackgroundSpan extends ReplacementSpan {
  private final static RectF mBgRect = new RectF();
  String lang;
  int start;
  int end;
  float maxWidth;
  StringBuilder sb = new StringBuilder();
  int padding;
  MDTheme theme;

  public FenseBackgroundSpan(String lang, MDTheme theme, float maxWidth) {
    this.lang = lang;
    this.maxWidth = maxWidth * 0.9f;
    this.padding = 16;
    this.theme = theme;
  }
  int width = 0;

  @Override
  public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt fm) {
    sb.append(text, start, end);
    float size = paint.getTextSize();
    paint.setTextSize(theme.textSize);
    final float textWidth = paint.measureText(
      text,
      start,
      text.charAt(end - 1) == '\n' ? end - 1 : end
    );
    width = Math.round(Math.min(Math.max(textWidth, width), maxWidth));

    if (this.end == end) {
      if (fm != null) {
        StaticLayout l = getLayout(paint);
        int lc = l.getLineCount();
        fm.top = -l.getHeight() - padding;
        fm.ascent = -l.getHeight() - padding;
        fm.leading = padding;
        fm.bottom = 0;
        fm.descent = padding;
      }
      paint.setTextSize(size);

      return width + padding * 2;
    } else {
      if (fm != null) {
        fm.top = 0;
        fm.bottom = 0;
        fm.descent = 0;
        fm.ascent = 0;
        fm.leading = 0;
      }
      paint.setTextSize(size);

      return 0;
    }
  }
  StaticLayout layout;

  StaticLayout getLayout(Paint paint) {
    if (layout != null) {
      return layout;
    }
    layout = StaticLayout.Builder
      .obtain(sb, 0, sb.charAt(sb.length() - 1) == '\n' ? sb.length() - 1 : sb.length(), (TextPaint) paint, width)
      .build();
    return layout;
  }
  @Override
  public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint p) {
    if (end + 1 == this.end) {
      canvas.save();

      Typeface tp = p.getTypeface();
      float s = p.getTextSize();

      final int paintColor = p.getColor();
      p.setTypeface(theme.codeTypeface);
      StaticLayout l = getLayout(p);
      l.getPaint().setTextSize((float)theme.textSize);
      // Draw the background
      mBgRect.set(Math.round(x),
        padding,
        Math.round(x + width + padding * 2),
        l.getHeight() + padding
      );

      canvas.translate(x, top);
      p.setColor(theme.codeBgColor);
      canvas.drawRect(mBgRect, p);
      mBgRect.set(0,
        0,
        Math.round(x + width + padding * 2),
        l.getHeight() + padding * 2
      );
      canvas.drawRoundRect(mBgRect, padding, padding, p);
      canvas.translate(
        padding,
        padding - ((float) l.getLineDescent(0) / 2)
      );
      p.setColor(theme.codeColor);
      l.draw(canvas);
      p.setColor(paintColor);
      p.setTypeface(tp);
      p.setTextSize(s);
      canvas.restore();

    }
  }
}

