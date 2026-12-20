package com.mygdx.kidsmanager.domain;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;

import java.util.List;

public class BabysitterActor extends Actor {
    // Direction textures: [idle, walk0, walk1, ..., walkN]
    private Texture[] downFrames;
    private Texture[] upFrames;
    private Texture[] leftFrames;
    private Texture[] rightFrames;
    private Texture currentFrame;

    private int direction = 0; // 0=down, 1=left, 2=right, 3=up
    // Visual character half-width within the canvas — used for carry positioning.
    // -1 = use canvas half-width (correct for hand-drawn sprites that fill the canvas).
    // Set explicitly for PixelLab sprites where the character doesn't fill the canvas.
    private float visualHalfWidth = -1f;
    private float animTimer = 0f;
    private static final float FRAME_DURATION = 0.2f;

    // Phone-idle animation: played when still for PHONE_IDLE_DELAY seconds
    private Texture[] idleAnimFrames = null;
    private float stillTimer = 0f;
    private static final float PHONE_IDLE_DELAY = 1.5f;
    private static final float IDLE_ANIM_FRAME_DURATION = 0.35f;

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

    // Carrying a kid
    private Kid carriedKid = null;
    private static final float CARRY_OFFSET_Y = 40f; // how high above babysitter the kid floats

    // Owner reference for stamina bar
    private Babysitter owner = null;
    private static Texture whitePixel;
    private static final float BAR_WIDTH = 50f;
    private static final float BAR_HEIGHT = 5f;
    private static final float BAR_OFFSET_Y = -10f; // below the actor
    // Bottom padding: pixels from canvas bottom to the visual character's feet.
    // 0 for hand-drawn sprites (fill canvas); set explicitly for PixelLab sprites.
    private float visualBottomPadding = 0f;

    /** Legacy constructor — loads the original hand-drawn babysitter sprites (2 walk frames). */
    public BabysitterActor(float x, float y) {
        this(x, y,
            new String[]{"hires/sitter_down_idle.png",  "hires/sitter_down_walk1.png",  "hires/sitter_down_walk2.png"},
            new String[]{"hires/sitter_up_idle.png",    "hires/sitter_up_walk1.png",    "hires/sitter_up_walk2.png"},
            new String[]{"hires/sitter_left_idle.png",  "hires/sitter_left_walk1.png",  "hires/sitter_left_walk2.png"},
            new String[]{"hires/sitter_right_idle.png", "hires/sitter_right_walk1.png", "hires/sitter_right_walk2.png"}
        );
    }

    /**
     * Custom-sprite constructor. Each array is [idle, walk0, walk1, ..., walkN].
     * All four arrays must have the same length.
     */
    public BabysitterActor(float x, float y,
                           String[] downPaths, String[] upPaths,
                           String[] leftPaths, String[] rightPaths) {
        setPosition(x, y);
        setSize(97.2f, 129.6f);
        targetX = x;
        targetY = y;

        downFrames  = loadFrames(downPaths);
        upFrames    = loadFrames(upPaths);
        leftFrames  = loadFrames(leftPaths);
        rightFrames = loadFrames(rightPaths);

        currentFrame = downFrames[0];

        if (whitePixel == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.WHITE);
            pm.fill();
            whitePixel = new Texture(pm);
            pm.dispose();
        }
    }

    private static Texture[] loadFrames(String[] paths) {
        Texture[] frames = new Texture[paths.length];
        for (int i = 0; i < paths.length; i++)
            frames[i] = new Texture(Gdx.files.internal(paths[i]));
        return frames;
    }

    public void setOwner(Babysitter owner) {
        this.owner = owner;
    }

    public void setObstacles(List<Kid> kids) {
        this.obstacles = kids;
    }

    public void setVisualHalfWidth(float halfWidth) { this.visualHalfWidth = halfWidth; }
    public void setVisualBottomPadding(float padding) { this.visualBottomPadding = padding; }

    public void setIdleAnimFrames(String[] paths) { idleAnimFrames = loadFrames(paths); }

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
            idleTimer = 0;
            stillTimer = 0f;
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
        this.stillTimer = 0f;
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
            float hw = visualHalfWidth < 0 ? getWidth() / 2f : visualHalfWidth;
            float stopDist = hw + APPROACH_DISTANCE;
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
        this.stillTimer = 0f;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (com.mygdx.kidsmanager.Screen.PlayScreen.isPaused) return;

        float scaledDelta = delta * com.mygdx.kidsmanager.Screen.PlayScreen.speedMultiplier;

        if (!moving) {
            currentSpeed = 0f;
            if (idleAnimFrames != null && !isPerformingAction) {
                stillTimer += scaledDelta;
                if (stillTimer >= PHONE_IDLE_DELAY) {
                    direction = 0; // face south before/during phone animation
                    int frameIdx = ((int) ((stillTimer - PHONE_IDLE_DELAY) / IDLE_ANIM_FRAME_DURATION)) % idleAnimFrames.length;
                    currentFrame = idleAnimFrames[frameIdx];
                } else {
                    currentFrame = getDirectionFrames()[0];
                }
            } else {
                currentFrame = getDirectionFrames()[0];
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

        animTimer += scaledDelta;
        int walkFrameCount = getDirectionFrames().length - 1; // index 0 is idle
        int walkFrame = ((int) (animTimer / FRAME_DURATION)) % walkFrameCount;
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
                if (kid.dead || kid == carriedKid) continue;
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

        // Keep carried kid attached above the babysitter
        if (carriedKid != null) {
            positionCarriedKid();
        }
    }

    private void positionCarriedKid() {
        if (carriedKid == null) return;
        float kidX, kidY;
        float bCX = getX() + getWidth() / 2f;
        float bCY = getY() + getHeight() / 2f;
        float hw = visualHalfWidth < 0 ? getWidth() / 2f : visualHalfWidth;
        switch (direction) {
            case 1: // left — kid on the left side, at hand height
                kidX = bCX - hw - carriedKid.getWidth() * 0.6f;
                kidY = bCY - carriedKid.getHeight() / 2f + 10f;
                break;
            case 2: // right — kid on the right side
                kidX = bCX + hw - carriedKid.getWidth() * 0.4f;
                kidY = bCY - carriedKid.getHeight() / 2f + 10f;
                break;
            case 3: // up — kid above, slightly overlapping
                kidX = bCX - carriedKid.getWidth() / 2f;
                kidY = getY() + getHeight() * 0.6f;
                break;
            default: // 0 = down — kid in front (below), at arm level
                kidX = bCX - carriedKid.getWidth() / 2f;
                kidY = getY() - carriedKid.getHeight() * 0.5f;
                break;
        }
        carriedKid.setPosition(kidX, kidY);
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

        // Stamina bar for hired babysitters
        if (owner != null) {
            float maxStamina = owner.workHours * owner.efficiency;
            float ratio = maxStamina > 0 ? (float) owner.stamina / maxStamina : 0f;
            float barX = getX() + (getWidth() - BAR_WIDTH) / 2f;
            float barY = getY() + visualBottomPadding + BAR_OFFSET_Y;

            // Background (dark)
            batch.setColor(0.2f, 0.2f, 0.2f, 0.8f * parentAlpha);
            batch.draw(whitePixel, barX, barY, BAR_WIDTH, BAR_HEIGHT);

            // Fill — green > yellow > red
            if (ratio > 0.5f) batch.setColor(0.2f, 0.85f, 0.3f, parentAlpha);
            else if (ratio > 0.2f) batch.setColor(1f, 0.85f, 0.1f, parentAlpha);
            else batch.setColor(1f, 0.25f, 0.2f, parentAlpha);
            batch.draw(whitePixel, barX, barY, BAR_WIDTH * ratio, BAR_HEIGHT);

            batch.setColor(Color.WHITE);
        }
    }

    @Override
    public com.badlogic.gdx.scenes.scene2d.Actor hit(float x, float y, boolean touchable) {
        return null; // clicks pass through to kids/floor below
    }

    public boolean isMoving() {
        return moving;
    }

    /** Aborts the current walk without triggering the arrival callback. */
    public void cancelMovement() {
        moving = false;
        onArrival = null;
        currentSpeed = 0f;
    }

    /** Pick up a kid — kid attaches above the babysitter and follows movement. */
    public void pickUpKid(Kid kid) {
        this.carriedKid = kid;
        positionCarriedKid();
    }

    /**
     * Put down the carried kid at its current position with a 0.25s slide-down animation.
     * Calls onDone when the animation finishes.
     */
    public void putDownKid(float finalX, float finalY, Runnable onDone) {
        if (carriedKid == null) { if (onDone != null) onDone.run(); return; }
        Kid kid = carriedKid;
        carriedKid = null; // detach so act() stops repositioning

        // Slide from current carried position down to the final floor position over 0.25s
        kid.addAction(com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence(
            com.badlogic.gdx.scenes.scene2d.actions.Actions.moveTo(finalX, finalY, 0.25f,
                com.badlogic.gdx.math.Interpolation.sineOut),
            com.badlogic.gdx.scenes.scene2d.actions.Actions.run(() -> {
                if (onDone != null) onDone.run();
            })
        ));
    }

    public boolean isCarrying() {
        return carriedKid != null;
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
