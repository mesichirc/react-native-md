package com.md;

import static com.md.Msg.msgs;

import android.util.Log;

import androidx.annotation.NonNull;

import com.facebook.react.uimanager.LayoutShadowNode;
import com.facebook.react.uimanager.annotations.ReactProp;
import com.facebook.react.views.view.ReactViewManager;
import com.facebook.yoga.YogaMeasureFunction;
import com.facebook.yoga.YogaMeasureMode;
import com.facebook.yoga.YogaMeasureOutput;
import com.facebook.yoga.YogaNode;

import java.util.Map;

public class MyShadowNode extends LayoutShadowNode implements YogaMeasureFunction {
    ReactViewManager view;
    int w = 0;
    int h = 0;
    String id;
    int count = 0;

    float avaSize = 0.1f;

    @Override
    public void markUpdated() {
        super.markUpdated();

        super.dirty();
    }

    public MyShadowNode(ReactViewManager viewManager) {
        this.view = viewManager;
        this.setMeasureFunction(this);
    }

    @Override
    public void setMeasureFunction(YogaMeasureFunction measureFunction) {
        super.setMeasureFunction(measureFunction);

    }
    @ReactProp(name="id")
    public void setId(@NonNull String id) {
        this.id = id;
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
    @Override
    public long measure(
            YogaNode node,
            float width, YogaMeasureMode widthMode,
            float height, YogaMeasureMode heightMode) {
        this.count = this.count + 1;

        Msg msg = msgs.get(this.id);
        int h = msg.layout.getHeight();

        return YogaMeasureOutput.make(width, h);
    }
}