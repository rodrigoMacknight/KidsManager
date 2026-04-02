package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

import java.util.List;

public class BabysitterActor extends Actor {
    // Direction textures: [idle, walk1, walk2]
    private Texture[] downFrames = new Texture[3];
    private Texture[] upFrames = new Texture[3];
    private Texture[] leftFrames = new Texture[3];
    private Texture[] rightFrames = new Texture[3];
    private Texture currentFrame;

    private int direction = 0; // 0=down, 1=left, 2=right, 3=up
    private float animTimer = 0f;
    private static final float FRAME_DURATION = 0.2f;

    private float targetX, targetY;
    private boolean moving = false;
    private float currentSpeed = 0f;

    private static final float BASE_SPEED = 300f;
    private float speedMultiplier = 1.0f; // Can be modified by traits
    private static final float ACCELERATION = 600f;
    private static final float DECELERATION = 800f;
    private static final float SLOW_DOWN_RADIUS = 100f;
    private static final float AVOIDANCE_RADIUS = 80f;
    private static final float AVOIDANCE_STRENGTH = 300f;

    private List<Kid> obstacles;
    private Runnable onArrival;

    // Idle behavior
    private boolean isAutonomous = false; // True for hired babysitters
    private boolean isPerformingAction = false; // True while action indicator is active
    private float idleTimer = 0f;
    private static final float MIN_IDLE_INTERVAL = 2f;
    private static final float MAX_IDLE_INTERVAL = 3f;
    private float nextIdleTime = 2f;

    public BabysitterActor(float x, float y) {
        setPosition(x, y);
        setSize(108, 144);
        targetX = x;
        targetY = y;

        downFrames[0] = new Texture(Gdx.files.internal("hires/sitter_down_idle.png"));
        downFrames[1] = new Texture(Gdx.files.internal("hires/sitter_down_walk1.png"));
        downFrames[2] = new Texture(Gdx.files.internal("hires/sitter_down_walk2.png"));

        upFrames[0] = new Texture(Gdx.files.internal("hires/sitter_up_idle.png"));
        upFrames[1] = new Texture(Gdx.files.internal("hires/sitter_up_walk1.png"));
        upFrames[2] = new Texture(Gdx.files.internal("hires/sitter_up_walk2.png"));

        leftFrames[0] = new Texture(Gdx.files.internal("hires/sitter_left_idle.png"));
        leftFrames[1] = new Texture(Gdx.files.internal("hires/sitter_left_walk1.png"));
        leftFrames[2] = new Texture(Gdx.files.internal("hires/sitter_left_walk2.png"));

        rightFrames[0] = new Texture(Gdx.files.internal("hires/sitter_right_idle.png"));
        rightFrames[1] = new Texture(Gdx.files.internal("hires/sitter_right_walk1.png"));
        rightFrames[2] = new Texture(Gdx.files.internal("hires/sitter_right_walk2.png"));

        currentFrame = downFrames[0];
    }

    public void setObstacles(List<Kid> kids) {
        this.obstacles = kids;
    }

    public void setSpeedMultiplier(float multiplier) {
        this.speedMultiplier = multiplier;
    }

    /** Enable autonomous idle wandering for hired babysitters */
    public void setAutonomous(boolean autonomous) {
        this.isAutonomous = autonomous;
        if (autonomous) {
            java.util.Random random = new java.util.Random();
            this.nextIdleTime = MIN_IDLE_INTERVAL + random.nextFloat() * (MAX_IDLE_INTERVAL - MIN_IDLE_INTERVAL);
        }
    }

    /** Mark babysitter as performing an action (prevents idle wandering) */
    public void setPerformingAction(boolean performing) {
        this.isPerformingAction = performing;
        if (performing) {
            idleTimer = 0; // Reset idle timer when starting action
        }
    }

    public boolean isPerformingAction() {
        return isPerformingAction;
    }

    private boolean avoidObstacles = true;

    public void moveTo(float x, float y) {
        this.targetX = x - getWidth() / 2;
        this.targetY = y - getHeight() / 2;
        this.moving = true;
        this.onArrival = null;
        this.avoidObstacles = true;
    }

    private static final float APPROACH_DISTANCE = 60f;

    public void moveToAndDo(float x, float y, Runnable action) {
        // Calculate a position next to the target (just touching) instead of on top
        float cx = getX() + getWidth() / 2;
        float cy = getY() + getHeight() / 2;
        float dx = x - cx;
        float dy = y - cy;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist > 0) {
            // Stop at the edge: offset by half our size + approach gap
            float stopDist = getWidth() / 2 + APPROACH_DISTANCE;
            float targetX = x - (dx / dist) * stopDist;
            float targetY = y - (dy / dist) * stopDist;
            this.targetX = targetX - getWidth() / 2;
            this.targetY = targetY - getHeight() / 2;
        } else {
            this.targetX = x - getWidth() / 2;
            this.targetY = y - getHeight() / 2;
        }

        this.moving = true;
        this.onArrival = action;
        this.avoidObstacles = false;
    }

    @Override
    public void act(float delta) {
        super.act(delta);

        float scaledDelta = delta * com.mygdx.kidsmanager.Screen.PlayScreen.speedMultiplier;

        if (!moving) {
            currentFrame = getDirectionFrames()[0];
            currentSpeed = 0f;

            // Idle wandering for autonomous babysitters (but not while performing actions)
            if (isAutonomous && !isPerformingAction) {
                idleTimer += scaledDelta;
                if (idleTimer >= nextIdleTime) {
                    idleTimer = 0f;
                    java.util.Random random = new java.util.Random();
                    nextIdleTime = MIN_IDLE_INTERVAL + random.nextFloat() * (MAX_IDLE_INTERVAL - MIN_IDLE_INTERVAL);

                    // Pick random destination within nursery bounds
                    // Matches PlayScreen: FLOOR_MIN_X=50, FLOOR_MAX_X=1180, FLOOR_MIN_Y=100, FLOOR_MAX_Y=576
                    float randomX = 50 + random.nextFloat() * 1130;
                    float randomY = 100 + random.nextFloat() * 476;
                    moveTo(randomX, randomY);
                }
            }

            return;
        }

        float cx = getX() + getWidth() / 2;
        float cy = getY() + getHeight() / 2;

        float dx = targetX - getX();
        float dy = targetY - getY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist < 2f) {
            setPosition(targetX, targetY);
            moving = false;
            currentSpeed = 0f;
            currentFrame = getDirectionFrames()[0];
            if (onArrival != null) {
                Runnable action = onArrival;
                onArrival = null;
                action.run();
            }
            return;
        }

        updateDirection(dx, dy);

        // Walk animation: alternate between walk1 and walk2
        animTimer += scaledDelta;
        int walkFrame = ((int) (animTimer / FRAME_DURATION)) % 2;
        currentFrame = getDirectionFrames()[walkFrame + 1];

        // Speed: ramp up, cruise, brake near target
        float maxSpeed = BASE_SPEED * speedMultiplier;
        float desiredSpeed;
        if (dist < SLOW_DOWN_RADIUS) {
            desiredSpeed = maxSpeed * (dist / SLOW_DOWN_RADIUS);
            desiredSpeed = Math.max(desiredSpeed, 20f);
        } else {
            desiredSpeed = maxSpeed;
        }

        if (currentSpeed < desiredSpeed) {
            currentSpeed += ACCELERATION * scaledDelta;
            if (currentSpeed > desiredSpeed) currentSpeed = desiredSpeed;
        } else {
            currentSpeed -= DECELERATION * scaledDelta;
            if (currentSpeed < desiredSpeed) currentSpeed = desiredSpeed;
        }

        float dirX = dx / dist;
        float dirY = dy / dist;

        // Avoidance (disabled when walking to a kid for an action)
        float avoidX = 0, avoidY = 0;
        if (avoidObstacles && obstacles != null) {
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
        setPosition(getX() + moveX * scaledDelta, getY() + moveY * scaledDelta);
    }

    private void updateDirection(float dx, float dy) {
        if (Math.abs(dx) > Math.abs(dy)) {
            direction = dx > 0 ? 2 : 1;
        } else {
            direction = dy > 0 ? 3 : 0;
        }
    }

    private Texture[] getDirectionFrames() {
        switch (direction) {
            case 1: return leftFrames;
            case 2: return rightFrames;
            case 3: return upFrames;
            default: return downFrames;
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(getColor());
        batch.draw(currentFrame, getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);
    }

    public boolean isMoving() {
        return moving;
    }

    /** Rough estimate of travel time to a world position, in seconds. */
    public float estimateTravelTime(float worldX, float worldY) {
        float cx = getX() + getWidth() / 2f;
        float cy = getY() + getHeight() / 2f;
        float dx = worldX - cx;
        float dy = worldY - cy;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float maxSpeed = BASE_SPEED * speedMultiplier;
        // 0.75 factor accounts for acceleration ramp-up and deceleration near target
        return distance / (maxSpeed * 0.75f);
    }
}
