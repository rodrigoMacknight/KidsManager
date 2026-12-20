package com.mygdx.kidsmanager.view;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.mygdx.kidsmanager.service.UITheme;

public final class PanelFactory {

    private PanelFactory() {
    }

    public static Table createOverlay(UITheme theme) {
        Table overlay = new Table();
        overlay.setFillParent(true);
        overlay.setBackground(theme.overlayDim);
        return overlay;
    }

    public static PanelRefs createPanel(UITheme theme, BitmapFont titleFont, String title, Runnable onClose) {
        Table root = new Table();
        root.setBackground(theme.panel);
        root.pad(4);

        Table inner = new Table();

        Table titleRow = new Table();
        titleRow.setBackground(theme.titleBar);
        titleRow.pad(6, 12, 6, 10);

        Label titleLabel = new Label(title, theme.titleStyle(titleFont));
        titleRow.add(titleLabel).expandX().fillX().left();
        if (onClose != null) {
            Label closeLabel = new Label("[X]", theme.titleStyle(titleFont));
            closeLabel.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    onClose.run();
                }
            });
            titleRow.add(closeLabel).right().padLeft(14);
        }

        titleRow.addListener(new InputListener() {
            float grabX;
            float grabY;

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                grabX = x;
                grabY = y;
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                root.moveBy(x - grabX, y - grabY);
            }
        });

        titleLabel.addListener(new InputListener() {
            float lastStageX;
            float lastStageY;

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                lastStageX = event.getStageX();
                lastStageY = event.getStageY();
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                root.moveBy(event.getStageX() - lastStageX, event.getStageY() - lastStageY);
                lastStageX = event.getStageX();
                lastStageY = event.getStageY();
            }
        });

        inner.add(titleRow).fillX().padBottom(2).row();

        Table content = new Table();
        content.defaults().left();
        content.pad(10, 14, 10, 14);
        inner.add(content).fill().row();

        root.add(inner).fill();
        return new PanelRefs(root, content, titleRow, titleLabel);
    }

    public static final class PanelRefs {
        public final Table root;
        public final Table content;
        public final Table titleRow;
        public final Label titleLabel;

        public PanelRefs(Table root, Table content, Table titleRow, Label titleLabel) {
            this.root = root;
            this.content = content;
            this.titleRow = titleRow;
            this.titleLabel = titleLabel;
        }
    }
}
