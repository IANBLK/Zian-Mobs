package com.ianblk.zianmobs;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Shared plumbing of the dungeon bosses: one timed attack at a time (damage lands on a fixed tick of the animation, never when it starts),
 * full death animation before removal, no despawn, no block breaking (no goal or explosion used). Area attacks only hit players.
 */
public abstract class BossMob extends Monster implements GeoEntity {
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 protected int attackTicks=-1,cooldown,hurtCooldown;protected String attack;protected LivingEntity victim;
 protected BossMob(EntityType<? extends Monster> type,Level level,int xp){super(type,level);xpReward=xp;setPersistenceRequired();}
 public abstract String asset();
 protected abstract int deathTicks();
 /** Animations fired with triggerAnim (attacks and reactions). */
 protected abstract String[] triggers();
 protected abstract RawAnimation base(boolean moving);
 protected abstract int length(String name);
 protected abstract void onAttackTick(String name,int tick);
 protected abstract void think();
 protected void step(){}
 /** Client side, every frame before the animation is chosen (animation speed, extra state). */
 protected void tune(AnimationState<BossMob> state){}
 protected int transition(){return 3;}
 protected String hitAnim(){return null;}
 protected boolean allowMove(){return true;}
 protected RawAnimation death(){return RawAnimation.begin().thenPlayAndHold("death");}
 protected void hold(){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
 protected boolean busy(){return attack!=null;}
 @Override protected void registerGoals(){
  goalSelector.addGoal(0,new FloatGoal(this));
  goalSelector.addGoal(2,new MeleeAttackGoal(this,1.1,false){@Override public boolean canUse(){return allowMove()&&!busy()&&super.canUse();}@Override public boolean canContinueToUse(){return allowMove()&&!busy()&&super.canContinueToUse();}});
  goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8){@Override public boolean canUse(){return allowMove()&&!busy()&&super.canUse();}});
  goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,12){@Override public boolean canUse(){return allowMove()&&super.canUse();}});
  targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
 }
 /* Vanilla melee only walks the boss into range: the damage comes from the timed attacks. */
 @Override public boolean doHurtTarget(Entity target){return false;}
 @Override public boolean removeWhenFarAway(double distance){return false;}
 @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){return false;}
 @Override public boolean hurt(DamageSource source,float amount){boolean hurt=super.hurt(source,amount);var anim=hitAnim();if(hurt&&anim!=null&&!level().isClientSide&&isAlive()&&attack==null&&hurtCooldown==0){hurtCooldown=40;triggerAnim("main",anim);}return hurt;}
 @Override protected void tickDeath(){deathTime++;if(deathTime>=deathTicks()&&!level().isClientSide&&!isRemoved()){level().broadcastEntityEvent(this,(byte)60);remove(Entity.RemovalReason.KILLED);}}
 protected void begin(String name){attack=name;attackTicks=0;getNavigation().stop();face(victim);triggerAnim("main",name);}
 @Override public void tick(){
  super.tick();
  if(level().isClientSide||!isAlive())return;
  if(cooldown>0)cooldown--;
  if(hurtCooldown>0)hurtCooldown--;
  step();
  if(attack==null){if(Tuning.attack(asset()).enabled())think();return;}
  hold();
  if(victim!=null&&victim.isAlive())face(victim);
  onAttackTick(attack,attackTicks);
  if(attack!=null&&++attackTicks>=length(attack)){attack=null;victim=null;cooldown=Tuning.attack(asset()).cooldown();}
 }
 protected void face(LivingEntity target){if(target==null)return;float yaw=(float)(Mth.atan2(target.getZ()-getZ(),target.getX()-getX())*57.29578)-90;setYRot(yaw);setYBodyRot(yaw);setYHeadRot(yaw);}
 protected List<Player> players(double radius){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(radius),p->p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&p.distanceToSqr(this)<=radius*radius);}
 /** Ground attacks: same floor (|dy| <= 2) and clear line of sight; roars skip this on purpose. */
 protected List<Player> grounded(double radius){return players(radius).stream().filter(p->Math.abs(p.getY()-getY())<=2&&hasLineOfSight(p)).toList();}
 protected boolean hit(LivingEntity target,double multiplier,double knock){boolean hurt=target.hurt(damageSources().mobAttack(this),(float)Math.min(getAttributeValue(Attributes.ATTACK_DAMAGE)*multiplier,target.getMaxHealth()*.8));/* no single hit kills a full-health player */if(hurt&&knock>0)target.knockback(knock,getX()-target.getX(),getZ()-target.getZ());return hurt;}
 protected void burst(ParticleOptions particle,double x,double y,double z,int count,double spread,double speed){if(level() instanceof ServerLevel server)server.sendParticles(particle,x,y,z,count,spread,spread/2,spread,speed);}
 /* one packet per effect: the particles are spread over the area instead of placed one by one */
 protected void ring(ParticleOptions particle,double radius,int count){if(level() instanceof ServerLevel server)server.sendParticles(particle,getX(),getY()+.2,getZ(),count,radius*.6,.15,radius*.6,.02);}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){
  var controller=new AnimationController<BossMob>(this,"main",transition(),state->{tune(state);return state.setAndContinue(isDeadOrDying()?death():base(state.isMoving()));});
  for(var name:triggers())controller.triggerableAnim(name,RawAnimation.begin().thenPlay(name));
  controllers.add(controller);
 }
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
