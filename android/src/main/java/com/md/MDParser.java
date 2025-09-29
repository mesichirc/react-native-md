package com.md;

import static com.md.Msg.sharedPaint;

import android.annotation.SuppressLint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.StaticLayout;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Objects;

public class MDParser {
  private static StyleSpan boldSpan() {
    return new StyleSpan(Typeface.BOLD);
  }

  private static AbsoluteSizeSpan hspan(MDTheme theme, int level) {
    return new AbsoluteSizeSpan(theme.headingSize[level - 1], true);
  }

  private static AbsoluteSizeSpan pspan(MDTheme theme) {
    return new AbsoluteSizeSpan(theme.textSize, true);
  }

  private static ForegroundColorSpan colorSpan(int color) {
    return new ForegroundColorSpan(color);
  }

  private static QuoteSpan quoteSpan(MDTheme theme) {
    return new QuoteSpan(theme.quoteColor, theme.gapWidth, theme.blockMargin);
  }
  private static StyleSpan emSpan() {
    return new StyleSpan(Typeface.ITALIC);
  }
  static int readIndex(ByteBuffer buf) throws RuntimeException {
    byte indexType = buf.get();
    if (indexType == MDCodePoint.index) {
      return buf.get();
    } else if (indexType == MDCodePoint.index4) {
      // TODO(sichirc): check endian
      return buf.getInt();
    }
    throw new RuntimeException("Invalid index type =" + String.valueOf(indexType) + ";");
  }

  private static FenseBackgroundSpan codeBackgroundSpan(String lang, float maxWidth) {
    return new FenseBackgroundSpan(lang, MDTheme.instance, maxWidth);
  }

  @SuppressLint("LongLogTag")
  static String readString(ByteBuffer buf, String[] strings) throws RuntimeException {
    return strings[readIndex(buf)];
  }
  static void parse(Msg msg, int width) {



    ArrayList<MDSpan> spansToApply = new ArrayList<>();
    if (msg.layout != null && msg.layout.getWidth() == width) {
      return;
    }

    msg.spans.clear();
    msg.offset = 0;
    msg.sb.clear();
    msg.sb.clearSpans();
    msg.buf.rewind();
    if (msg.title != null && msg.title.length() > 0) {
      // TODO: move to other layout, to constraint number of lines
      MDSpan span = new MDSpan();
      MDSpan spanT = new MDSpan();
      span.addSpan(boldSpan());
      span.addSpan(hspan(MDTheme.instance, 6));
      span.addSpan(colorSpan(MDTheme.instance.textColor));
      span.start = msg.offset;
      msg.sb.append(msg.title);
      msg.offset += msg.title.length();
      span.end = msg.offset;
      span.apply(msg.sb);
      msg.sb.append("\n");
      msg.offset++;
    }

    byte b;
    while (msg.buf.position() != msg.buf.capacity()) {
      b = msg.buf.get();
      switch (b) {
        case (MDCodePoint.h_start) -> {
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          b = msg.buf.get();
          span.addSpan(hspan(MDTheme.instance, b));
          msg.spans.add(span);
        }
        case MDCodePoint.p_start -> {
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          span.addSpan(pspan(MDTheme.instance));
          span.addSpan(colorSpan(MDTheme.instance.textColor));
          msg.spans.add(span);
        }
        case MDCodePoint.fence_start -> {
          byte codeChar = msg.buf.get();
          String lang = readString(msg.buf, msg.strings);
          String info = readString(msg.buf, msg.strings);
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          FenseBackgroundSpan sspan = codeBackgroundSpan(lang, width);
          span.addSpan(sspan);
          msg.spans.add(span);
        }
        case MDCodePoint.fence_end -> {
          MDSpan span = msg.spans.remove(msg.spans.size() - 1);
          span.end = msg.offset;
          FenseBackgroundSpan fs = span.findSpan(FenseBackgroundSpan.class);
          if (fs != null) {
            fs.start = span.start;
            fs.end = span.end;
          }
          spansToApply.add(span);
        }
        case MDCodePoint.p_end, MDCodePoint.h_end, MDCodePoint.quote_end, MDCodePoint.li_end -> {
          MDSpan span = msg.spans.remove(msg.spans.size() - 1);
          span.end = msg.offset;
          spansToApply.add(span);
        }
        case MDCodePoint.quote_start -> {
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          span.addSpan(quoteSpan(MDTheme.instance));
          msg.spans.add(span);
        }
        case MDCodePoint.bold_start -> {
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          span.addSpan(boldSpan());
          span.addSpan(colorSpan(MDTheme.instance.linkColor));
          msg.spans.add(span);
        }
        case MDCodePoint.bold_end, MDCodePoint.em_end -> {
          MDSpan span = msg.spans.remove(msg.spans.size() - 1);
          span.end = msg.offset;
          spansToApply.add(span);
        }
        case MDCodePoint.em_start -> {
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          span.addSpan(emSpan());
          span.addSpan(colorSpan(MDTheme.instance.linkColor));
          msg.spans.add(span);
        }
        case MDCodePoint.txt -> {
          String str = readString(msg.buf, msg.strings);
          Log.i("readString", str);
          msg.sb.append(str);
          msg.offset += str.length();
        }
        case MDCodePoint.link_start -> {
          String src = readString(msg.buf, msg.strings);
          String title = readString(msg.buf, msg.strings);
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          ClickableUrlSpan us = new ClickableUrlSpan(src, MDTheme.instance);
          span.addSpan(us);
          msg.spans.add(span);
        }
        case MDCodePoint.link_end -> {
          MDSpan span = msg.spans.remove(msg.spans.size() - 1);
          span.end = msg.offset;
          spansToApply.add(span);
        }
        case MDCodePoint.ul_start -> {
          byte mark = msg.buf.get();
          msg.addList(new MDList(MDList.UL, (char)mark));
        }
        case MDCodePoint.ol_start -> {
          byte mark = msg.buf.get();
          int start = readIndex(msg.buf);
          MDList list = new MDList(MDList.OL, (char) mark);
          list.start = start;
          msg.addList(list);
        }
        case MDCodePoint.ul_end, MDCodePoint.ol_end -> {
          msg.sb.append("\n");
          msg.removeLastList();
          msg.offset++;
        }
        case MDCodePoint.li_start -> {
          msg.sb.append("\n");
          msg.offset++;
          MDList list = msg.getLastList();
          int listOffset = msg.getListOffset();
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          for (int i = 0; i < listOffset; i++) {
            msg.sb.append(" ");
            msg.sb.append(" ");
            msg.offset += 2;
          }
          if (list.type == MDList.OL) {
            String count = String.valueOf(list.getCount());
            msg.sb.append(count);
            msg.offset += count.length();
            list.addItem();
          }
          msg.sb.append(list.mark);
          msg.offset++;
          msg.sb.append(" ");
          msg.offset++;
          span.addSpan(pspan(MDTheme.instance));
          span.addSpan(colorSpan(MDTheme.instance.textColor));
          msg.spans.add(span);
        }
        case MDCodePoint.img -> {
          String src = readString(msg.buf, msg.strings);
          if (msg.imgs != null && msg.imgs.size() > 0) {
            // need to filter out images from meta
            // TODO: use metadata for this images instead of static sizes
            for (int i = 0; i < msg.imgs.size(); i++) {
              if (Objects.equals(msg.imgs.get(i).url, src)) {
                msg.imgs.remove(i);
                break;
              }
            }
          }

          // TODO: add title
          String title = readString(msg.buf, msg.strings);
          String alt = "alt";
          if (msg.buf.get(msg.buf.position()) == MDCodePoint.img_alt) {
            b = msg.buf.get();
            alt = readString(msg.buf, msg.strings);
          }

          colorDrawable.setBounds(0, 0, width / 2, width / 2);
          AsyncDrawableSpan is = new AsyncDrawableSpan(colorDrawable, src);
          msg.addDrawable(is);
          MDSpan span = new MDSpan();
          span.start = msg.offset;
          msg.offset += alt.length();
          span.end = msg.offset;
          span.addSpan(is);
          msg.sb.append(alt);
          spansToApply.add(span);
        }
      }
    }

    for (int i = spansToApply.size()-1; i >= 0; i--) {
      spansToApply.get(i).apply(msg.sb);
    }

    StaticLayout.Builder builder = StaticLayout.Builder
      .obtain(msg.sb,0, msg.offset, sharedPaint, width);
    msg.layout = builder.build();
  }

  static private final ColorDrawable colorDrawable = new ColorDrawable(MDTheme.instance.codeBgColor);
}
