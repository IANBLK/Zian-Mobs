package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.Frostmaw;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class FrostmawRenderer extends GeoEntityRenderer<Frostmaw> {
 public FrostmawRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
  public ResourceLocation getModelResource(Frostmaw mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/frostmaw.geo.json");}
  public ResourceLocation getTextureResource(Frostmaw mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/entity/frostmaw.png");}
  public ResourceLocation getAnimationResource(Frostmaw mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/frostmaw.animation.json");}
 });shadowRadius=1.3f;/* scale 1: the model is already ~4.1 blocks tall, matching the 2.2 x 3.8 hitbox */}
 @Override protected float getDeathMaxRotation(Frostmaw mob){return 0;}
}
