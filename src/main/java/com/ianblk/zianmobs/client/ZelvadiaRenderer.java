package com.ianblk.zianmobs.client;
import com.ianblk.zianmobs.Zelvadia;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class ZelvadiaRenderer extends GeoEntityRenderer<Zelvadia> {
 public ZelvadiaRenderer(EntityRendererProvider.Context context){super(context,new GeoModel<>(){
  public ResourceLocation getModelResource(Zelvadia mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","geo/zelvadia.geo.json");}
  public ResourceLocation getTextureResource(Zelvadia mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","textures/entity/zelvadia.png");}
  public ResourceLocation getAnimationResource(Zelvadia mob){return ResourceLocation.fromNamespaceAndPath("zianmobs","animations/zelvadia.animation.json");}
 });shadowRadius=2f;withScale(.57f);/* the model spans ~13.4 blocks of wings and ~12.5 with the tail: .57 gives ~7.6 / 7, matching the 3.5 x 2.5 hitbox */}
 private final java.util.Map<Zelvadia,float[]> lean=new java.util.WeakHashMap<>();
 /* pitch follows the vertical speed and the body banks into turns, both eased toward their target every frame and limited to 25 degrees; unverified sign convention */
 @Override protected void applyRotations(Zelvadia mob,PoseStack pose,float age,float yaw,float partial,float scale){
  super.applyRotations(mob,pose,age,yaw,partial,scale);
  var smooth=lean.computeIfAbsent(mob,m->new float[2]);float pitch=0,roll=0;
  if(mob.airborne()&&mob.isAlive()){pitch=Mth.clamp((float)(mob.getY()-mob.yo)*90,-25,25);roll=Mth.clamp(Mth.wrapDegrees(mob.getYRot()-mob.yRotO)*3,-25,25);}
  smooth[0]+=(pitch-smooth[0])*.08f;smooth[1]+=(roll-smooth[1])*.08f;
  double middle=mob.getBbHeight()*.5;pose.translate(0,middle,0);pose.mulPose(Axis.XP.rotationDegrees(-smooth[0]));pose.mulPose(Axis.ZP.rotationDegrees(smooth[1]));pose.translate(0,-middle,0);
 }
 @Override protected float getDeathMaxRotation(Zelvadia mob){return 0;}
}
