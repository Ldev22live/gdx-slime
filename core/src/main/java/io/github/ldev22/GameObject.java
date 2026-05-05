package io.github.ldev22;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public abstract class GameObject {
    //github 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passkey
    protected final Rectangle rect;
    protected Texture texture;

    public GameObject(float x, float y, float width, float height, Texture texture){
        this.rect = new Rectangle(x, y, width, height);
        this.texture = texture;
    }

    public GameObject(float x, float y, float width, float height){
        this(x, y, width, height, null);
    }

    public boolean overlaps(GameObject other){
        return rect.overlaps(other.rect);
    }


}
