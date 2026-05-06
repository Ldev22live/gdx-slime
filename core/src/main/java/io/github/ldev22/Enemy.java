package io.github.ldev22;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

public class Enemy extends GameObject{
    private static final float SCALE = 1/32f;
    private static final float SPEED = 1.5f;

    private final Player player;
    public Enemy(float x, float y, Texture texture, Player player){
        super(x, y, texture.getWidth() * SCALE, texture.getHeight() * SCALE, texture);
        this.player = player;

    }

    @Override
    void update(float deltaTime) {
        Vector2 direction = player.getCenter(TMP_VEC2)
            .sub(rect.x + rect.width / 2f, rect.y + rect.height / 2f)
            .nor()
            .scl(SPEED * deltaTime);

        rect.setPosition(rect.getX() + direction.x, rect.getY() + direction.y);
    }

    public static Enemy spawn(Viewport viewport, Texture texture, Player player){
        int edge = MathUtils.random(3);
        float x,y;
        switch (edge){
            case 0: // TOP
                x = MathUtils.random() * viewport.getWorldWidth();
                y = viewport.getWorldHeight();
                break;
            case 1: // RIGHT
                x = viewport.getWorldWidth();
                y = MathUtils.random() * viewport.getWorldHeight();
                break;
            case 2: // BOTTOM
                x = MathUtils.random() * viewport.getWorldWidth();
                y = -texture.getHeight() * SCALE;
                break;
            default: // LEFT
                x = -texture.getWidth() * SCALE;
                y = MathUtils.random() * viewport.getWorldHeight();
                break;
        }

        return new Enemy(x, y, texture, player);
    }
}
