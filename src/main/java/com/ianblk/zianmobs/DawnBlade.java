package com.ianblk.zianmobs;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.*;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Sword with a GeckoLib model (rotations on several axes do not fit a vanilla item model). The renderer lives in client/ and is only built on the client. */
public final class DawnBlade extends SwordItem implements GeoItem {
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 public DawnBlade(Tier tier,Properties properties){super(tier,properties);}
 @Override public void createGeoRenderer(Consumer<GeoRenderProvider> consumer){consumer.accept(new GeoRenderProvider(){private com.ianblk.zianmobs.client.DawnBladeRenderer renderer;@Override public BlockEntityWithoutLevelRenderer getGeoItemRenderer(){if(renderer==null)renderer=new com.ianblk.zianmobs.client.DawnBladeRenderer();return renderer;}});}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
