package com.md;

import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;

import java.util.ArrayList;

public class MDSpan {
  int start = 0;
  int end = 0;
  // not allocate array if only one span
  ArrayList<Object> spans;
  // for most ranges we will have only one span
  Object span = null;

  String spansString() {
    return start + " - " + end;
  }

  public <T> T findSpan(Class<T> klass) {
    if (this.span.getClass() == klass) {
      return (T)this.span;
    }
    for (int i = 0; i < this.spans.size(); i++) {
      if (this.spans.get(i).getClass() == klass) {
        return (T)this.spans.get(i);
      }
    }
    return null;
  }

  void apply(SpannableStringBuilder builder) {
    if (this.span == null) {
      return;
    }
    builder.setSpan(this.span, start, end, 0);
    if (this.spans != null && this.spans.size() > 0) {
      int size = this.spans.size();
      for (int i = 0; i < size; i++) {
        builder.setSpan(this.spans.get(i), start, end , 0);
      }
    }
  }

  void addSpan(Object span) {
    if (this.span == null) {
      this.span = span;
    } else {
      if (spans == null) {
        spans = new ArrayList<>();
      }
      spans.add(span);
    }
  }
}
