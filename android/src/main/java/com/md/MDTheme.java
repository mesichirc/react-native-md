package com.md;

import android.graphics.Color;
import android.graphics.Typeface;

public class MDTheme {
  static MDTheme instance = new MDTheme.Builder().build();

  private static final float[] HEADING_SIZES = {
    2.F, 1.5F, 1.17F, 1.F, .83F, .67F,
  };

  final int textSize;
  final int[] headingSize;
  final int blockMargin;
  final int textColor;
  final int linkColor;
  final int listItemColor;
  final int gapWidth;
  final int codeColor;
  final int codeBgColor;
  final int codePadding;
  final int quoteColor;
  final Typeface codeTypeface;
  final Typeface textTypeface;
  final int itemSeparatorColor;
  final int itemSeparatorHeight;
  final int itemBgColor;

  public MDTheme(MDTheme.Builder builder) {
    this.codeTypeface = builder.codeTypeface;
    this.textTypeface = builder.textTypeface;
    this.headingSize = builder.headingSize;
    this.blockMargin = builder.blockMargin;
    this.textColor = builder.textColor;
    this.linkColor = builder.linkColor;
    this.listItemColor = builder.listItemColor;
    this.codeColor = builder.codeColor;
    this.codeBgColor = builder.codeBgColor;
    this.codePadding = builder.codePadding;
    this.textSize = builder.textSize;
    this.quoteColor = builder.quoteColor;
    this.gapWidth = builder.gapWidth;
    this.itemSeparatorColor = builder.itemSeparatorColor;
    this.itemSeparatorHeight = builder.itemSeparatorHeight;
    this.itemBgColor = builder.itemBgColor;
  }

  static class Builder {
    int[] headingSize = {32, 30, 28, 26, 24, 22};
    private int textSize = 14;
    private int blockMargin = 8;
    private int textColor = Color.BLACK;
    private int linkColor = textColor;
    private int listItemColor = textColor;
    private int codeColor = textColor;
    private int codeBgColor = 0;
    private int codePadding = 0;
    private Typeface codeTypeface = Typeface.MONOSPACE;
    private Typeface textTypeface = Typeface.SERIF;
    private int quoteColor = 0;
    private int gapWidth = 0;
    private int itemSeparatorColor = 0;
    private int itemSeparatorHeight = 0;
    private int itemBgColor = 0;

    public MDTheme build() {
      return new MDTheme(this);
    }
    public Builder setItemBgColor(int c) {
      this.itemBgColor = c;
      return this;
    }
    public Builder setItemSeparatorHeight(int c) {
      this.itemSeparatorHeight = c;
      return this;
    }

    public Builder setItemSeparatorColor(int c) {
      this.itemSeparatorColor = c;
      return this;
    }
    public Builder setQuoteColor(int c) {
      this.quoteColor = c;
      return this;
    }

    public Builder setGapWidth(int w) {
      this.gapWidth = w;
      return this;
    }

    public Builder setTextSize(int p) {
      this.textSize = p;
      return this;
    }

    public Builder setH1(int h1) {
      headingSize[0] = h1;
      return this;
    }

    public Builder setH2(int h2) {
      headingSize[1] = h2;
      return this;
    }
    public Builder setH3(int h3) {
      headingSize[2] = h3;
      return this;
    }

    public Builder setH4(int h4) {
      headingSize[3] = h4;
      return this;
    }
    public Builder setH5(int h5) {
      headingSize[4] = h5;
      return this;
    }
    public Builder setH6(int h6) {
      headingSize[5] = h6;
      return this;
    }

    public Builder setTextTypeface(Typeface textTypeface) {
      this.textTypeface = textTypeface;
      return this;
    }

    public Builder setCodeTypeface(Typeface codeTypeface) {
      this.codeTypeface = codeTypeface;
      return this;
    }

    public Builder setCodePadding(int codePadding) {
      this.codePadding = codePadding;
      return this;
    }

    public Builder setCodeBgColor(int codeBgColor) {
      this.codeBgColor = codeBgColor;
      return this;
    }

    public Builder setCodeColor(int codeColor) {
      this.codeColor = codeColor;
      return this;
    }

    public Builder setListItemColor(int listItemColor) {
      this.listItemColor = listItemColor;
      return this;
    }

    public Builder setLinkColor(int linkColor) {
      this.linkColor = linkColor;
      return this;
    }

    public Builder setBlockMargin(int blockMargin) {
      this.blockMargin = blockMargin;
      return this;
    }

    public Builder setTextColor(int textColor) {
      this.textColor = textColor;
      return this;
    }
  }

}
