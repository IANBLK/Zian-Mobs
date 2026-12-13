package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.AnglerfishArmor;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public final class AnglerfishArmorRenderer extends GeoArmorRenderer<AnglerfishArmor.Piece> {
 public AnglerfishArmorRenderer(){super(new GeoModel<>(){
  public ResourceLocation getModelResource(AnglerfishArmor.Piece item){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/anglerfish_armor.geo.json");}
  public ResourceLocation getTextureResource(AnglerfishArmor.Piece item){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/models/armor/anglerfish_armor.png");}
  public ResourceLocation getAnimationResource(AnglerfishArmor.Piece item){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/static_model.animation.json");}
 });}
}
