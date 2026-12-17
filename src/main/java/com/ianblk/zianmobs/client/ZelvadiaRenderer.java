package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.Zelvadia;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class ZelvadiaRenderer extends GeoEntityRenderer<Zelvadia> {
 public ZelvadiaRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
  public ResourceLocation getModelResource(Zelvadia mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/zelvadia.geo.json");}
  public ResourceLocation getTextureResource(Zelvadia mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/entity/zelvadia.png");}
  public ResourceLocation getAnimationResource(Zelvadia mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/zelvadia.animation.json");}
 });shadowRadius=2f;withScale(.57f);/* the model spans ~13.4 blocks of wings and ~12.5 with the tail: .57 gives ~7.6 / 7, matching the 3.5 x 2.5 hitbox */}
 @Override protected float getDeathMaxRotation(Zelvadia mob){return 0;}
}
