package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.Morghul;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class MorghulRenderer extends GeoEntityRenderer<Morghul> {
 public MorghulRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
  public ResourceLocation getModelResource(Morghul mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/morghul.geo.json");}
  public ResourceLocation getTextureResource(Morghul mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/entity/morghul.png");}
  public ResourceLocation getAnimationResource(Morghul mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/morghul.animation.json");}
 });shadowRadius=1.6f;withScale(.37f);/* the model is ~13.5 blocks tall with wings: .37 gives ~5 blocks, matching the 3.0 x 5.0 hitbox */}
 @Override protected float getDeathMaxRotation(Morghul mob){return 0;}
}
