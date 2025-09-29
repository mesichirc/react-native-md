package com.md;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MDDivider extends RecyclerView.ItemDecoration {

  public MDDivider() {
    sharedDrawable.setColor(MDTheme.instance.itemSeparatorColor);
  }

  static private final ColorDrawable sharedDrawable = new ColorDrawable(MDTheme.instance.itemSeparatorColor);
  static private final Rect mBounds = new Rect();

  private final int height = MDTheme.instance.itemSeparatorHeight;
  @Override
  public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
    outRect.set(0, 0, 0, height);
  }

  @Override
  public void onDraw(@NonNull Canvas c, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
    c.save();
    final int left;
    final int right;
    //noinspection AndroidLintNewApi - NewApi lint fails to handle overrides.
    if (parent.getClipToPadding()) {
      left = parent.getPaddingLeft();
      right = parent.getWidth() - parent.getPaddingRight();
      c.clipRect(left, parent.getPaddingTop(), right,
        parent.getHeight() - parent.getPaddingBottom());
    } else {
      left = 0;
      right = parent.getWidth();
    }

    final int childCount = parent.getChildCount();
    for (int i = 0; i < childCount - 1; i++) {
      final View child = parent.getChildAt(i);
      parent.getDecoratedBoundsWithMargins(child, mBounds);
      final int bottom = mBounds.bottom + Math.round(child.getTranslationY());
      final int top = bottom - height;
      sharedDrawable.setBounds(left, top, right, bottom);
      sharedDrawable.draw(c);
    }
    c.restore();
  }
}
