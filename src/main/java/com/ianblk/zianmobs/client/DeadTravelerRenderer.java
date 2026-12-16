package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.DeadTravelerSkeleton;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class DeadTravelerRenderer extends GeoEntityRenderer<DeadTravelerSkeleton> {
 public DeadTravelerRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
  public ResourceLocation getModelResource(DeadTravelerSkeleton mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/dead_traveler_skeleton.geo.json");}
  public ResourceLocation getTextureResource(DeadTravelerSkeleton mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/entity/dead_traveler_skeleton.png");}
  public ResourceLocation getAnimationResource(DeadTravelerSkeleton mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/dead_traveler_skeleton.animation.json");}
 });shadowRadius=.4f;}
}
