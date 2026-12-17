package com.ianblk.zianmobs;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Morghul, Beast of the Abyss: claw grab, ground slam, shard barrage, core beam, abyss roar and a one-time enrage under half health.
 * shortcut: the shard barrage and the beam are instant hit scans with particles (no projectile entities); upgrade if real projectiles are wanted.
 */
public final class Morghul extends BossMob {
 private static final ResourceLocation RAGE=ResourceLocation.fromNamespaceAndPath("zianmobs","morghul_enrage");
 /* animation lengths in ticks; impact ticks come from the keyframes (claw 1.3 s via Tuning windup, slam 1.05 s, barrage volleys 1.3/1.9/2.5 s, beam 1.35-3.55 s, roar 1.0 s) */
 private static final Map<String,Integer> LENGTH=Map.of("claw_grab",60,"ground_slam",54,"shard_barrage",80,"core_beam",96,"abyss_roar",64,"enrage",80);
 private static final double SLAM_RADIUS=5,BEAM_RANGE=20;
 private int slamCd=100,shardCd=100,beamCd=200,roarCd=300;
 public Morghul(EntityType<? extends Monster> type,Level level){super(type,level,500);}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,600).add(Attributes.ATTACK_DAMAGE,14).add(Attributes.ARMOR,10).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.FOLLOW_RANGE,40).add(Attributes.KNOCKBACK_RESISTANCE,.9);}
 @Override public String asset(){return "morghul";}
 @Override protected int deathTicks(){return 100;}
 @Override protected String[] triggers(){return new String[]{"claw_grab","ground_slam","shard_barrage","core_beam","abyss_roar","enrage","hit"};}
 @Override protected String hitAnim(){return "hit";}
 @Override protected int length(String name){return LENGTH.getOrDefault(name,60);}
 @Override protected RawAnimation base(boolean moving){return RawAnimation.begin().thenLoop(moving?"walk":"idle");}
 private boolean enraged(){return getAttribute(Attributes.ATTACK_DAMAGE).hasModifier(RAGE);}
 @Override protected void step(){
  if(slamCd>0)slamCd--;if(shardCd>0)shardCd--;if(beamCd>0)beamCd--;if(roarCd>0)roarCd--;
  if(attack==null&&!enraged()&&getHealth()<=getMaxHealth()*.5f){
   /* permanent modifiers are saved with the entity, so the enrage survives a reload and never repeats */
   getAttribute(Attributes.ATTACK_DAMAGE).addOrReplacePermanentModifier(new AttributeModifier(RAGE,.2,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
   getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(RAGE,.2,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
   victim=getTarget();begin("enrage");
  }
 }
 @Override protected void think(){
  var target=getTarget();var config=Tuning.attack(asset());
  if(target==null||!target.isAlive()||cooldown>0)return;
  victim=target;double distance=distanceTo(target);boolean sight=hasLineOfSight(target);
  if(roarCd<=0&&distance<=config.roarRadius()&&!players(config.roarRadius()).isEmpty()){roarCd=config.roarCooldown();begin("abyss_roar");}
  else if(distance<=SLAM_RADIUS&&slamCd<=0&&random.nextInt(3)==0){slamCd=240;begin("ground_slam");}
  else if(distance<=config.radius())begin("claw_grab");
  else if(sight&&distance>=6&&distance<=16&&shardCd<=0){shardCd=200;begin("shard_barrage");}
  else if(sight&&distance>=6&&distance<=BEAM_RANGE&&beamCd<=0){beamCd=360;begin("core_beam");}
 }
 @Override protected void onAttackTick(String name,int tick){
  var config=Tuning.attack(asset());
  switch(name){
   case "claw_grab"->{if(tick==config.windup()&&victim!=null&&victim.isAlive()&&distanceToSqr(victim)<=config.radius()*config.radius()*1.3&&hasLineOfSight(victim)){hit(victim,config.multiplier(),.9);playSound(SoundEvents.RAVAGER_ATTACK,1.5f,.6f);}}
   case "ground_slam"->{if(tick==21)slam();}
   case "shard_barrage"->{if(tick==26||tick==38||tick==50)volley();}
   case "core_beam"->{if(tick>=28&&tick<=70&&tick%7==0)beam();}
   case "abyss_roar"->{if(tick==20)roar(config);}
   case "enrage"->{if(tick==30){playSound(SoundEvents.ENDER_DRAGON_GROWL,2,.7f);burst(ParticleTypes.SOUL_FIRE_FLAME,getX(),getY()+2,getZ(),60,1.5,.15);}}
   default->{}
  }
 }
 private void slam(){
  playSound(SoundEvents.RAVAGER_STUNNED,2,.5f);
  for(var player:grounded(SLAM_RADIUS))hit(player,.9,1.4);
  ring(ParticleTypes.EXPLOSION,SLAM_RADIUS*.5,6);ring(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.DEEPSLATE.defaultBlockState()),SLAM_RADIUS,36);ring(ParticleTypes.POOF,SLAM_RADIUS*.8,24);
 }
 private void volley(){
  playSound(SoundEvents.AMETHYST_CLUSTER_BREAK,2,.6f);
  var look=Vec3.directionFromRotation(0,getYRot());var from=position().add(0,getBbHeight()*.6,0);
  var shard=new BlockParticleOption(ParticleTypes.BLOCK,Blocks.AMETHYST_BLOCK.defaultBlockState());
  for(int i=1;i<=16;i++)burst(shard,from.x+look.x*i,from.y+look.y*i-i*.08,from.z+look.z*i,3,.8,.05);
  for(var player:players(16)){var flat=player.position().subtract(position()).multiply(1,0,1).normalize();if(flat.dot(look)>=.82&&hasLineOfSight(player))hit(player,.5,.3);}
 }
 private void beam(){
  var origin=getEyePosition();var look=Vec3.directionFromRotation(0,getYRot());
  var aim=victim!=null&&victim.isAlive()?victim.getBoundingBox().getCenter().subtract(origin).normalize():look;
  var end=level().clip(new ClipContext(origin,origin.add(aim.scale(BEAM_RANGE)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this)).getLocation();
  playSound(SoundEvents.WARDEN_SONIC_BOOM,1.5f,.7f);
  double length=end.subtract(origin).length();
  for(double d=1;d<=length;d+=1.5){var p=origin.add(aim.scale(d));burst(ParticleTypes.DRAGON_BREATH,p.x,p.y,p.z,3,.25,.02);burst(ParticleTypes.ELECTRIC_SPARK,p.x,p.y,p.z,1,.3,.1);}
  for(var player:players(BEAM_RANGE+2))if(player.getBoundingBox().inflate(.4).clip(origin,end).isPresent())hit(player,.35,.2);
 }
 private void roar(Tuning.Attack config){
  playSound(SoundEvents.ENDER_DRAGON_GROWL,2.5f,.6f);
  for(var player:players(config.roarRadius())){player.knockback(.9,getX()-player.getX(),getZ()-player.getZ());player.addEffect(new MobEffectInstance(MobEffects.DARKNESS,config.roarSeconds()*20,0));player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,config.roarSeconds()*20,0));}
  ring(ParticleTypes.SCULK_SOUL,config.roarRadius()*.5,24);ring(ParticleTypes.SCULK_SOUL,config.roarRadius(),48);
 }
}
