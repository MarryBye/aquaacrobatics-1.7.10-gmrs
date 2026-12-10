package com.marrybye.aquaacrobatics.entity.player;

import com.marrybye.aquaacrobatics.entity.EntitySize;
import com.marrybye.aquaacrobatics.entity.Pose;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public interface IPlayerResizeable {

    boolean canSwim();

    void updateSwimming();

    boolean getEyesInWaterPlayer();

    float getWaterVision();

    float getWidth();

    float getHeight();

    EntitySize getSize(Pose poseIn);

    void recalculateSize();

    boolean isResizingAllowed();

    boolean isActuallySneaking();

    float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn);

    /**
     * Eye/camera offset above the feet for a pose, matching the 1.13+ values.
     * <p>
     * Client side this is the local player's {@code yOffset} (in 1.7.10 the local player's {@code posY} sits at eye
     * level), server side it is what {@code EntityPlayerMP#getEyeHeight} reports. Both sides read it from here so
     * that the camera and the server's ray tracing can never drift apart.
     */
    float getPoseYOffset(Pose poseIn);

    void setPose(Pose poseIn);

    Pose getPose();

    boolean isPoseClear(Pose poseIn);

    boolean getShouldBeDead();

    boolean isSwimming();

    boolean isActuallySwimming();

    @SideOnly(Side.CLIENT)
    boolean isVisuallySwimming();

    void setSwimming(boolean flag);

    float getSwimAnimation(float partialTicks);

    boolean canForceCrawling();

    boolean isForcingCrawling();

    void setForcingCrawling(boolean flag);

}
