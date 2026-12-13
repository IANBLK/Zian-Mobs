package com.ianblk.zianmobs;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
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

/**
 * Hostile winged mob. shortcut: no sustained flight (ground navigation), she leaps and glides with slow fall;
 * the fly animations play while she is airborne. Upgrade to FlyingMoveControl if full flight is wanted.
 */
public final class Succubus extends Monster implements GeoEntity {
 private final AnimatableInstanceCache cache=GeckoLibUtil.createInstanceCache(this);
 private int swoopCooldown=40;
 public Succubus(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=10;}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.3).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.2);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.1,false));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,10));goalSelector.addGoal(7,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
 @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){return false;}
 @Override public boolean hurt(DamageSource source,float amount){boolean hurt=super.hurt(source,amount);if(hurt&&!level().isClientSide)triggerAnim("main","hurt");return hurt;}
 @Override public void tick(){
  super.tick();
  var delta=getDeltaMovement();
  if(!onGround()&&!isInWater()&&delta.y<-.1)setDeltaMovement(delta.x,-.1,delta.z);
  if(level().isClientSide||!isAlive())return;
  if(swoopCooldown>0)swoopCooldown--;
  var target=getTarget();
  if(target!=null&&swoopCooldown==0&&onGround()&&!isInWater()){double distance=distanceTo(target);if(distance>=4&&distance<=9&&hasLineOfSight(target)){var dir=target.position().subtract(position()).multiply(1,0,1).normalize();setDeltaMovement(dir.x*.7,.5,dir.z*.7);hasImpulse=true;swoopCooldown=80+random.nextInt(60);}}
 }
 @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers){controllers.add(new AnimationController<>(this,"main",3,state->{
  if(isInWater())return state.setAndContinue(RawAnimation.begin().thenLoop("swim"));
  if(!onGround()){if(getDeltaMovement().y<-.08)return state.setAndContinue(RawAnimation.begin().thenLoop("fly_glide"));return state.setAndContinue(RawAnimation.begin().thenLoop(getDeltaMovement().horizontalDistanceSqr()>.0025?"fly":"fly_hover"));}
  if(state.isMoving())return state.setAndContinue(RawAnimation.begin().thenLoop(isAggressive()?"run":"walk"));
  return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
 }).triggerableAnim("hurt",RawAnimation.begin().thenPlay("hurt")));}
 @Override public AnimatableInstanceCache getAnimatableInstanceCache(){return cache;}
}
