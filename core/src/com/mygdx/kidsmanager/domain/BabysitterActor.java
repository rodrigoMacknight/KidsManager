package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

import java.util.List;

public class BabysitterActor extends Actor {
    private Texture texture;
    private float targetX, targetY;
    private boolean moving = false;
    private float currentSpeed = 0f;
    private float totalDistance = 0f;

    private static final float MAX_SPEED = 300f;
    private static final float ACCELERATION = 600f;     // ramp up
    private static final float DECELERATION = 800f;     // ramp down (faster than accel for snappy stop)
    private static final float SLOW_DOWN_RADIUS = 100f; // start braking within this distance
    private static final float AVOIDANCE_RADIUS = 80f;
    private static final float AVOIDANCE_STRENGTH = 300f;

    public BabysitterActor(float x, float y, String label, Color color) {
        setPosition(x, y);
        setSize(50, 70);
        targetX = x;
        targetY = y;

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        texture = new Texture(pixmap);
        pixmap.dispose();
    }

    public void moveTo(float x, float y) {
        this.targetX = x - getWidth() / 2;
        this.targetY = y - getHeight() / 2;
        this.moving = true;
        // Calculate total distance for speed scaling
        float dx = targetX - getX();
        float dy = targetY - getY();
        this.totalDistance = (float) Math.sqrt(dx * dx + dy * dy);
    }

    private List<Kid> obstacles;

    public void setObstacles(List<Kid> kids) {
        this.obstacles = kids;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!moving) return;

        float cx = getX() + getWidth() / 2;
        float cy = getY() + getHeight() / 2;

        float dx = targetX - getX();
        float dy = targetY - getY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist < 2f) {
            setPosition(targetX, targetY);
            moving = false;
            currentSpeed = 0f;
            return;
        }

        // Target speed: ramp up at start, slow down near target
        float desiredSpeed;
        if (dist < SLOW_DOWN_RADIUS) {
            // Brake: speed proportional to remaining distance
            desiredSpeed = MAX_SPEED * (dist / SLOW_DOWN_RADIUS);
            desiredSpeed = Math.max(desiredSpeed, 20f); // minimum so it doesn't crawl forever
        } else {
            desiredSpeed = MAX_SPEED;
        }

        // Smoothly accelerate or decelerate toward desired speed
        if (currentSpeed < desiredSpeed) {
            currentSpeed += ACCELERATION * delta;
            if (currentSpeed > desiredSpeed) currentSpeed = desiredSpeed;
        } else {
            currentSpeed -= DECELERATION * delta;
            if (currentSpeed < desiredSpeed) currentSpeed = desiredSpeed;
        }

        float dirX = dx / dist;
        float dirY = dy / dist;

        // Avoidance force from nearby kids
        float avoidX = 0, avoidY = 0;
        if (obstacles != null) {
            for (Kid kid : obstacles) {
                if (kid.dead) continue;
                float kidCx = kid.getX() + kid.getWidth() / 2;
                float kidCy = kid.getY() + kid.getHeight() / 2;
                float ox = cx - kidCx;
                float oy = cy - kidCy;
                float oDist = (float) Math.sqrt(ox * ox + oy * oy);

                if (oDist < AVOIDANCE_RADIUS && oDist > 0) {
                    float force = (AVOIDANCE_RADIUS - oDist) / AVOIDANCE_RADIUS;
                    avoidX += (ox / oDist) * force * AVOIDANCE_STRENGTH;
                    avoidY += (oy / oDist) * force * AVOIDANCE_STRENGTH;
                }
            }
        }

        float moveX = dirX * currentSpeed + avoidX;
        float moveY = dirY * currentSpeed + avoidY;

        setPosition(getX() + moveX * delta, getY() + moveY * delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(getColor());
        batch.draw(texture, getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);
    }

    public boolean isMoving() {
        return moving;
    }

    public void dispose() {
        texture.dispose();
    }
}
