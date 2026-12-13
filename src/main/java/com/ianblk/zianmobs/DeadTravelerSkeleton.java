package com.ianblk.zianmobs;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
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

/** Skeleton with sword and buckler: timed slash (damage at its impact tick), a frontal block that breaks after three hits, then a short stun. */
public final class DeadTravelerSkeleton extends Monster implements GeoEntity {
 private static final EntityDataAccessor<Boolean> BLOCKING=SynchedEntityData.defineId(DeadTravelerSkeleton.class,EntityDataSerializers.BOOLEAN);
 private static final int BLOCK_TICKS=60,STUN_TICKS=35;
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 private int attackTicks=-1,cooldown,blockTicks,blockCooldown=100,shieldHits,stun;private LivingEntity victim;
 public DeadTravelerSkeleton(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=8;}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,45).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.MOVEMENT_SPEED,.26).add(Attributes.FOLLOW_RANGE,32).add(Attributes.ARMOR,4);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(BLOCKING,false);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.15,false));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,8));goalSelector.addGoal(7,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
 public boolean blocking(){return entityData.get(BLOCKING);}
 public String asset(){return "dead_traveler_skeleton";}
 /* Vanilla melee only asks for the attack; the damage lands once at the impact tick. */
 @Override public boolean doHurtTarget(Entity target){if(!(target instanceof LivingEntity living)||cooldown>0||attackTicks>=0||stun>0||blocking()||!Tuning.attack(asset()).enabled())return false;victim=living;attackTicks=0;cooldown=Tuning.attack(asset()).cooldown();getNavigation().stop();triggerAnim("main","slash");playSound(SoundEvents.SKELETON_AMBIENT,.8f,.6f);return true;}
 @Override public boolean hurt(DamageSource source,float amount){
  if(!level().isClientSide&&blocking()&&!source.is(DamageTypeTags.BYPASSES_SHIELD)&&source.getSourcePosition()!=null){
   var look=getViewVector(1).multiply(1,0,1).normalize();var to=source.getSourcePosition().subtract(position()).multiply(1,0,1).normalize();
   if(to.dot(look)>.2){playSound(SoundEvents.SHIELD_BLOCK,1,1);if(++shieldHits>=3){playSound(SoundEvents.SHIELD_BREAK,1,1);setBlocking(false);stun=STUN_TICKS;blockCooldown=300;triggerAnim("main","block_destroy");}return false;}
  }
  return super.hurt(source,amount);
 }
 private void setBlocking(boolean value){entityData.set(BLOCKING,value);if(!value)blockTicks=0;}
 @Override public void tick(){
  super.tick();
  if(level().isClientSide||!isAlive())return;
  if(cooldown>0)cooldown--;
  if(blockCooldown>0)blockCooldown--;
  if(stun>0){stun--;getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);return;}
  if(blocking()){getNavigation().stop();if(--blockTicks<=0){setBlocking(false);stun=STUN_TICKS;blockCooldown=200;triggerAnim("main","block_stop");}return;}
  var target=getTarget();
  if(attackTicks<0){if(target!=null&&blockCooldown==0&&random.nextInt(60)==0&&distanceToSqr(target)<=36&&getSensing().hasLineOfSight(target)){shieldHits=0;blockTicks=BLOCK_TICKS;setBlocking(true);}return;}
  getNavigation().stop();
  if(victim!=null&&victim.isAlive())getLookControl().setLookAt(victim,30,30);
  if(++attackTicks==Tuning.attack(asset()).windup())impact();
  if(attackTicks>=Math.max(25,Tuning.attack(asset()).windup()+8)){attackTicks=-1;victim=null;}
 }
 private void impact(){var radius=Tuning.attack(asset()).radius();if(victim!=null&&victim.isAlive()&&distanceToSqr(victim)<=radius*radius&&hasLineOfSight(victim)&&victim.hurt(damageSources().mobAttack(this),(float)(getAttributeValue(Attributes.ATTACK_DAMAGE)*Tuning.attack(asset()).multiplier())))victim.knockback(.5,getX()-victim.getX(),getZ()-victim.getZ());}
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){controllers.add(new AnimationController<>(this,"main",3,state->{
  if(blocking())return state.setAndContinue(RawAnimation.begin().then("begin_block",Animation.LoopType.PLAY_ONCE).thenLoop("block"));
  if(state.isMoving())return state.setAndContinue(RawAnimation.begin().thenLoop(getTarget()!=null&&isAggressive()?"charge":"walk"));
  return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
 }).triggerableAnim("slash",RawAnimation.begin().thenPlay("slash")).triggerableAnim("block_destroy",RawAnimation.begin().thenPlay("block_destroy")).triggerableAnim("block_stop",RawAnimation.begin().thenPlay("block_stop")));}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
