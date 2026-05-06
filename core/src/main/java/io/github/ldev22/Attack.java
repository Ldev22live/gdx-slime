package io.github.ldev22;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;

public class Attack extends GameObject{
    private static final float DURATION = 0.4f;
    private float lifeSpan = DURATION;
    private static final float SIZE = 1f;
    private final Animation<Texture> attackAnimation;

    public Attack(Vector2 position, Vector2 direction, Animation<Texture> animation){
        super(position.x - SIZE / 2 + direction.x * SIZE * 0.75f, position.y - SIZE / 2 + direction.y * SIZE * 0.75f, SIZE, SIZE);
        this.attackAnimation = animation;
    }
    @Override
    void update(float deltaTime) {
        this.lifeSpan -= deltaTime;
    }

    public boolean isDone(){
        return lifeSpan <= 0;
    }

    @Override
    public void draw(Batch batch) {
        float animationDuration = attackAnimation.getAnimationDuration();
        float animationPercent = 1f - (Math.max(0f, lifeSpan) / DURATION);
        float stateTime = animationDuration * animationPercent;
        texture = attackAnimation.getKeyFrame(stateTime, true);
        super.draw(batch);
    }
}
