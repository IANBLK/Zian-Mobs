package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.DawnBlade;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public final class DawnBladeRenderer extends GeoItemRenderer<DawnBlade> {
 public DawnBladeRenderer(){super(new GeoModel<>(){
  public ResourceLocation getModelResource(DawnBlade item){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/dawn_blade.geo.json");}
  public ResourceLocation getTextureResource(DawnBlade item){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/item/dawn_blade.png");}
  public ResourceLocation getAnimationResource(DawnBlade item){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/static_model.animation.json");}
 });}
}
