package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.Succubus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public final class SuccubusRenderer extends GeoEntityRenderer<Succubus> {
 public SuccubusRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
  public ResourceLocation getModelResource(Succubus mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/succubus.geo.json");}
  public ResourceLocation getTextureResource(Succubus mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/entity/succubus.png");}
  public ResourceLocation getAnimationResource(Succubus mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/succubus.animation.json");}
 });shadowRadius=.4f;addRenderLayer(new AutoGlowingGeoLayer<>(this));}
}
