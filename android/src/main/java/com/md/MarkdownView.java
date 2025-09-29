package com.md;

import static androidx.appcompat.content.res.AppCompatResources.getDrawable;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;

import com.facebook.drawee.backends.pipeline.Fresco;
import com.facebook.drawee.drawable.ScalingUtils;
import com.facebook.drawee.generic.GenericDraweeHierarchy;
import com.facebook.drawee.generic.GenericDraweeHierarchyBuilder;
import com.facebook.drawee.generic.RoundingParams;
import com.facebook.drawee.interfaces.DraweeController;
import com.facebook.drawee.view.DraweeHolder;
import com.facebook.react.bridge.Arguments;
import com.facebook.react.bridge.ReactContext;
import com.facebook.react.bridge.WritableMap;
import com.facebook.react.uimanager.LayoutShadowNode;
import com.facebook.react.uimanager.events.RCTEventEmitter;
import com.facebook.react.views.view.ReactViewGroup;
import com.facebook.react.views.view.ReactViewManager;
import com.facebook.yoga.YogaMeasureFunction;
import com.facebook.yoga.YogaMeasureMode;
import com.facebook.yoga.YogaMeasureOutput;
import com.facebook.yoga.YogaNode;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Objects;

@SuppressLint("ViewConstructor")
public class MarkdownView extends ReactViewGroup implements Drawable.Callback {
  Msg msg = null;
  WeakReference<MDEventEmitter> eventEmitter;
  boolean isAttached = false;
  private ArrayList<DraweeHolder<GenericDraweeHierarchy>> draweeHolders;
  @Override
  protected boolean verifyDrawable(@NonNull Drawable who) {
    super.verifyDrawable(who);
    if (msg.drawables != null) {
      int size = msg.drawables.size();
      for (int i = 0; i < size; i++) {
        if (msg.drawables.get(i).getDrawable() == who) {
          return true;
        }
      }
    }
    return false;
  }


  public void handlePress(String id) {
    WritableMap event = Arguments.createMap();
    event.putString("id", id);
    ReactContext reactContext = (ReactContext)getContext();
    reactContext.getJSModule(RCTEventEmitter.class)
            .receiveEvent(getId(), "handlePress", event);

  }

  public void handleUrl(String url) {
    WritableMap event = Arguments.createMap();
    event.putString("url", url);
    ReactContext reactContext = (ReactContext)getContext();
    reactContext.getJSModule(RCTEventEmitter.class)
            .receiveEvent(getId(), "handleUrl", event);

  }

  @Override
  public void invalidateDrawable(@NonNull Drawable drawable) {
    invalidate();
  }

  boolean hasDrawable(Msg msg, String url) {
    boolean res = false;
    for (int i = 0; i < msg.drawables.size(); i++) {
      if (Objects.equals(msg.drawables.get(i).url, url)) {
        res = true;
        break;
      }
    }
    return res;
  }

  void initDraweeHolders(Msg msg) {
    draweeHolders = null;
    if (msg.drawables != null) {
      int size = msg.drawables.size();
      for (int i = 0; i < size; i++) {
        AsyncDrawableSpan ds = msg.drawables.get(i);
        DraweeHolder<GenericDraweeHierarchy> dh = getDraweeHolder(initDraweeHolder());
        Drawable drawable = dh.getTopLevelDrawable();
        assert drawable != null;
        drawable.setBounds(ds.getDrawable().getBounds());
        ds.setDrawable(drawable);

        DraweeController controller = Fresco.newDraweeControllerBuilder()
          .setUri(Uri.parse(ds.url))
          .setOldController(dh.getController())
          .build();

        dh.setController(controller);
        ds.getDrawable().setCallback(this);
      }
    }

    if (msg.imgs != null && msg.imgs.size() > 0) {
      assert msg.layout != null;
      int side = msg.layout.getWidth() / 3;
      int i = 0;
      int top = 0;

      while (i < msg.imgs.size()) {
        DraweeHolder<GenericDraweeHierarchy> dh1 = getDraweeHolder(initDraweeHolder());
        Drawable drawable = dh1.getTopLevelDrawable();
        assert drawable != null;
        int bottom = top + side;
        drawable.setBounds(0, top, side, bottom);
        DraweeController c1 = Fresco.newDraweeControllerBuilder()
          .setUri(Uri.parse(msg.imgs.get(i).url))
          .setOldController(dh1.getController())
          .build();
        dh1.setController(c1);
        drawable.setCallback(this);
        i++;
        if (i >= msg.imgs.size()) {
          break;
        }
        DraweeHolder<GenericDraweeHierarchy> dh2 = getDraweeHolder(initDraweeHolder());
        Drawable drawable2 = dh2.getTopLevelDrawable();
        assert drawable2 != null;
        drawable2.setBounds(side, top, side * 2, bottom);
        DraweeController c2 = Fresco.newDraweeControllerBuilder()
          .setUri(Uri.parse(msg.imgs.get(i).url))
          .setOldController(dh2.getController())
          .build();
        dh2.setController(c2);
        drawable2.setCallback(this);
        i++;
        if (i >= msg.imgs.size()) {
          break;
        }
        DraweeHolder<GenericDraweeHierarchy> dh3 = getDraweeHolder(initDraweeHolder());
        Drawable drawable3 = dh3.getTopLevelDrawable();
        assert drawable3 != null;
        drawable2.setBounds(side * 2, top, side * 3, bottom);
        DraweeController c3 = Fresco.newDraweeControllerBuilder()
          .setUri(Uri.parse(msg.imgs.get(i).url))
          .setOldController(dh3.getController())
          .build();
        dh3.setController(c3);
        drawable3.setCallback(this);
        i++;
        top += side;
      }
    }
  }


  private int initDraweeHolder() {
    GenericDraweeHierarchy dh = new GenericDraweeHierarchyBuilder(getResources())
      .setActualImageScaleType(ScalingUtils.ScaleType.FIT_CENTER)
      .build();
    if (draweeHolders == null) {
      draweeHolders = new ArrayList<>();
    }
    int id = draweeHolders.size();
    draweeHolders.add(DraweeHolder.create(dh, getContext()));
    if (isAttached) {
      draweeHolders.get(id).onAttach();
    }
    return id;
  }

  private DraweeHolder<GenericDraweeHierarchy> initAvaDraweeHolder() {
    GenericDraweeHierarchy gdh = new GenericDraweeHierarchyBuilder(getResources())
      .setActualImageScaleType(ScalingUtils.ScaleType.FIT_CENTER)
      .setRoundingParams(RoundingParams.fromCornersRadius(w * avaSize))
      .build();
    if (draweeHolders == null) {
      draweeHolders = new ArrayList<>();
    }
    DraweeHolder<GenericDraweeHierarchy> dh = DraweeHolder.create(gdh, getContext());
    if (isAttached) {
      dh.onAttach();
    }
    return dh;
  }


  public DraweeHolder<GenericDraweeHierarchy> getDraweeHolder(int id) {
    return draweeHolders.get(id);
  }

  private void procDraweeHoldersAttach() {
    isAttached = true;
    if (draweeHolders != null) {
      int size = draweeHolders.size();
      for (int i = 0; i < size; i++) {
        draweeHolders.get(i).onAttach();
      }
    }
  }

  private void procDraweeHoldersDetach() {
    isAttached = true;
    if (draweeHolders != null) {
      int size = draweeHolders.size();
      for (int i = 0; i < size; i++) {
        draweeHolders.get(i).onDetach();
      }
    }
  }

  @Override
  protected void onAttachedToWindow() {
    super.onAttachedToWindow();
    procDraweeHoldersAttach();
  }

  @Override
  protected void onDetachedFromWindow() {
    super.onDetachedFromWindow();
    procDraweeHoldersDetach();
  }

  @Override
  public void onStartTemporaryDetach() {
    super.onStartTemporaryDetach();
    procDraweeHoldersDetach();
  }

  @Override
  public void onFinishTemporaryDetach() {
    super.onFinishTemporaryDetach();
    procDraweeHoldersAttach();
  }

  public MarkdownView(Context ctx, WeakReference<MDEventEmitter> eventEmitter) {
    super(ctx);
    setBackgroundColor(MDTheme.instance.itemBgColor);
    this.eventEmitter = eventEmitter;
  }
  int w = 0;
  int h = 0;

  float avaSize = 0.1f;
  private long startClick = 0;
  OnPressCallback touched = null;
  @Override
  public boolean onTouchEvent(MotionEvent event) {
    assert msg.layout != null;
    float x = event.getX() - avaSize * msg.layout.getWidth();
    float y = event.getY();

    int b = event.getAction();
    switch (event.getAction()) {
      case MotionEvent.ACTION_DOWN -> {
        startClick = event.getEventTime();
        if (msg.drawables != null) {
          for (int i = 0; i < msg.drawables.size(); i++) {
            Rect rect = msg.drawables.get(i).bounds;
            if (rect.contains((int) x, (int) y)) {
              touched = msg.drawables.get(i);
              return true;
            }
          }
        }
        assert msg.layout != null;
        int line = msg.layout.getLineForVertical((int)y);
        int off = msg.layout.getOffsetForHorizontal(line, (int)x);
        ClickableUrlSpan[] urlSpans = msg.sb.getSpans(off, off, ClickableUrlSpan.class);
        if (urlSpans.length != 0) {
          touched = urlSpans[0];
          return true;
        }
      }
      case MotionEvent.ACTION_UP -> {

        if (touched != null) {
          if (touched instanceof AsyncDrawableSpan) {
            if (((AsyncDrawableSpan) touched).bounds.contains((int) x, (int) y)) {
              MDEventEmitter eventEmitter = this.eventEmitter.get();
              if (eventEmitter != null) {
                handleUrl(((AsyncDrawableSpan) touched).url);
              }
              performClick();
              touched = null;
              return true;
            }
          } else if (touched instanceof ClickableUrlSpan) {
            assert msg.layout != null;
            int line = msg.layout.getLineForVertical((int)y);
            int off = msg.layout.getOffsetForHorizontal(line, (int)x);
            ClickableUrlSpan[] urlSpans = msg.sb.getSpans(off, off, ClickableUrlSpan.class);
            for (int i = 0; i < urlSpans.length; i++) {
              if (urlSpans[i] == touched) {
                handleUrl(urlSpans[i].url);
                performClick();
                touched = null;
                return true;
              }
            }
          }
          touched = null;
        } else {
          if (event.getEventTime() - startClick < 500 && !Objects.equals(msg.type, "SYSTEM_MSG_TYPES")) {
            handlePress(msg.id);
          }
        }
      }
    }

    return true;
  }

  int calcHeight(Msg msg) {
    assert msg.layout != null;
    int width = (int) (msg.layout.getWidth() / 3.0f);
    int h = Math.max(msg.layout.getHeight(), (int)(w * avaSize));
    if (msg.files != null && msg.files.length > 0) {
      h += msg.files.length * 24 + MDTheme.instance.blockMargin;
    }

    if (msg.imgs != null && msg.imgs.size() > 0) {
      int imgLength = msg.imgs.size();
      imgLength = (imgLength - (imgLength % 3)) / 3 + 1;
      h += width * imgLength + MDTheme.instance.blockMargin;
    }
    return h;
  }


  protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
    int widthMode = MeasureSpec.getMode(widthMeasureSpec);
    int widthSize = MeasureSpec.getSize(widthMeasureSpec);
    int heightMode = MeasureSpec.getMode(heightMeasureSpec);
    int heightSize = MeasureSpec.getSize(heightMeasureSpec);

    w = widthSize;

    if (msg == null) {
      setMeasuredDimension(10, heightMeasureSpec);
      return;
    }

    if (msg.layout == null) {
      MDParser.parse(msg, (int)(w * (1.0f - avaSize)));
      initDraweeHolders(msg);
    }
    h = calcHeight(msg);

    if (heightMode == MeasureSpec.EXACTLY) {
      //Must be this size
      h = heightSize;
    } else if (heightMode == MeasureSpec.AT_MOST) {
      //Can't be bigger than...
      h = Math.min(h, heightSize);
    }
    setMeasuredDimension(widthSize, h);
  }
  DraweeHolder<GenericDraweeHierarchy> avaDh = null;

  void drawAva(@NonNull Canvas canvas) {
    if (msg == null) {
      return;
    }
    boolean first = avaDh == null;
    avaDh = initAvaDraweeHolder();
    DraweeController ctrl = Fresco.newDraweeControllerBuilder()
            .setUri(msg.avatar)
            .setOldController(avaDh.getController())
            .build();
    avaDh.setController(ctrl);
    Drawable d = avaDh.getTopLevelDrawable();
    assert d != null;

    d.setCallback(this);
    d.setBounds(0, 0, (int)(avaSize * w) - padding, (int)(avaSize * w) - padding);
    d.draw(canvas);
  }

  StaticLayout drawReplyCount() {
    String text = ">"+msg.replyCount.toString();
    TextPaint textPaint = new TextPaint();
    textPaint.setAntiAlias(true);
    textPaint.setTextSize(MDTheme.instance.textSize);
    textPaint.setColor(MDTheme.instance.textColor);
    int width = (int) textPaint.measureText(text);
    return new StaticLayout(text, textPaint, (int) width, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0, false);
  }
  final int padding = 12;

  protected void onDraw(@NonNull Canvas canvas) {
    super.onDraw(canvas);
    canvas.save();
    if (Objects.equals(msg.type, "MSG_TYPE")) {
      canvas.translate((avaSize * w) + 16, 0);
    } else  {
      canvas.translate(16, 0);
    }

    assert msg.layout != null;
    msg.layout.draw(canvas);
    if (msg.imgs != null && msg.imgs.size() > 0) {
      canvas.translate(0, msg.layout.getHeight() + (float) MDTheme.instance.blockMargin / 2);
      int firstItem = draweeHolders.size() - msg.imgs.size();
      for (int i = 0; i < msg.imgs.size(); i++) {
        Objects.requireNonNull(draweeHolders.get(firstItem + i).getTopLevelDrawable()).draw(canvas);
      }
    }
    canvas.restore();
    drawAva(canvas);
    if (msg.replyCount != 0 && msg.replyCount != null) {
      StaticLayout l = drawReplyCount();
      canvas.translate(w - l.getWidth(), msg.layout.getHeight() - l.getHeight());
      l.draw(canvas);
    }
  }

  public void setMsgId(String id) {
    Msg msg = Msg.msgs.get(id);
    if (msg == null) {
      return;
    }

    this.initDraweeHolders(msg);
    if (this.msg == null || !Objects.equals(this.msg.id, id)) {
      this.msg = msg;
    }
    this.invalidate();
    this.requestLayout();
  }
}
