package com.md;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Parcel;
import android.text.Layout;
import android.text.ParcelableSpan;
import android.text.TextUtils;
import android.text.style.LeadingMarginSpan;

import androidx.annotation.ColorInt;
import androidx.annotation.IntRange;
import androidx.annotation.NonNull;
import androidx.annotation.Px;

public class QuoteSpan implements LeadingMarginSpan {
  /**
   * Default stripe width in pixels.
   */
  public static final int STANDARD_STRIPE_WIDTH_PX = 2;
  /**
   * Default gap width in pixels.
   */
  public static final int STANDARD_GAP_WIDTH_PX = 2;
  /**
   * Default color for the quote stripe.
   */
  @ColorInt
  public static final int STANDARD_COLOR = 0xff0000ff;
  @ColorInt
  private final int mColor;
  @Px
  private final int mStripeWidth;
  @Px
  private final int mGapWidth;
  /**
   * Creates a {@link QuoteSpan} with the default values.
   */
  public QuoteSpan() {
    this(STANDARD_COLOR, STANDARD_STRIPE_WIDTH_PX, STANDARD_GAP_WIDTH_PX);
  }
  /**
   * Creates a {@link QuoteSpan} based on a color.
   *
   * @param color the color of the quote stripe.
   */
  public QuoteSpan(@ColorInt int color) {
    this(color, STANDARD_STRIPE_WIDTH_PX, STANDARD_GAP_WIDTH_PX);
  }
  /**
   * Creates a {@link QuoteSpan} based on a color, a stripe width and the width of the gap
   * between the stripe and the text.
   *
   * @param color       the color of the quote stripe.
   * @param stripeWidth the width of the stripe.
   * @param gapWidth    the width of the gap between the stripe and the text.
   */
  public QuoteSpan(@ColorInt int color, @IntRange(from = 0) int stripeWidth,
                   @IntRange(from = 0) int gapWidth) {
    mColor = color;
    mStripeWidth = stripeWidth;
    mGapWidth = gapWidth;
  }
  /**
   * Create a {@link QuoteSpan} from a parcel.
   */
  public QuoteSpan(@NonNull Parcel src) {
    mColor = src.readInt();
    mStripeWidth = src.readInt();
    mGapWidth = src.readInt();
  }

  /**
   * Get the color of the quote stripe.
   *
   * @return the color of the quote stripe.
   */
  @ColorInt
  public int getColor() {
    return mColor;
  }
  /**
   * Get the width of the quote stripe.
   *
   * @return the width of the quote stripe.
   */
  public int getStripeWidth() {
    return mStripeWidth;
  }
  /**
   * Get the width of the gap between the stripe and the text.
   *
   * @return the width of the gap between the stripe and the text.
   */
  public int getGapWidth() {
    return mGapWidth;
  }
  @Override
  public int getLeadingMargin(boolean first) {
    return mStripeWidth + mGapWidth;
  }
  @Override
  public void drawLeadingMargin(@NonNull Canvas c, @NonNull Paint p, int x, int dir,
                                int top, int baseline, int bottom,
                                @NonNull CharSequence text, int start, int end,
                                boolean first, @NonNull Layout layout) {
    Paint.Style style = p.getStyle();
    int color = p.getColor();
    p.setStyle(Paint.Style.FILL);
    p.setColor(mColor);
    c.drawRect(x, top, x + dir * mStripeWidth, bottom, p);
    p.setStyle(style);
    p.setColor(color);
  }
  @Override
  public String toString() {
    return "QuoteSpan{"
      + "color=" + String.format("#%08X", getColor())
      + ", stripeWidth=" + getStripeWidth()
      + ", gapWidth=" + getGapWidth()
      + '}';
  }
}
