package com.ianblk.zianmobs;
import com.ianblk.zianmobs.core.ZelvadiaFlow;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Zelvadia, a dragon that sleeps, fights on the ground and from the air, can be knocked out of the sky and is vulnerable while it struggles on the ground.
 * The state is a server-side machine synced to the client as one int that picks the animation.
 * shortcut: no tail_somersault / recover_air / knockdown_ground animations (crash_land covers the fall); no dodge pathing, only a sideways impulse; flight is a
 * steered velocity with collisions (move() through travel), no pathfinding around walls: if it cannot make progress for 5 s it lands.
 */
public final class Zelvadia extends BossMob {
 private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(Zelvadia.class,EntityDataSerializers.INT);
 private static final int GROUND=ZelvadiaFlow.GROUND,SLEEP=ZelvadiaFlow.SLEEP,WAKE=ZelvadiaFlow.WAKE,TAKEOFF=ZelvadiaFlow.TAKEOFF,AIR=ZelvadiaFlow.AIR,LANDING=ZelvadiaFlow.LANDING,DOWN_AIR=ZelvadiaFlow.DOWN_AIR,CRASH=ZelvadiaFlow.CRASH,STRUGGLE=ZelvadiaFlow.STRUGGLE,GET_UP=ZelvadiaFlow.GET_UP;
 /* animation lengths in ticks; impacts from the keyframes: bite 0.55 s (Tuning windup), tail_swipe 0.6 s, roar 1.0 s, ether_breath 1.3-1.9 s */
 private static final Map<String,Integer> LENGTH=Map.of("bite",19,"tail_swipe",28,"roar",50,"ether_breath",47,"dodge_air",16);
 private static final int SWIPE_IMPACT=12,ROAR_IMPACT=20;
 private static final double SWIPE_RADIUS=4,BREATH_RANGE=14;
 private final List<float[]> recent=new ArrayList<>();
 private int stateTicks,noTarget,airCd=200,swipeCd=60,roarCd=400,breathCd=200,dodgeCd,hurtAnimCd,airLimit,stuck;
 private double angle;private Vec3 lastPos=Vec3.ZERO;
 /* descent before landing; client-side memory of the flight animation so it only changes after 15 ticks (with the fly/glide transitions) */
 private int descendTicks,flightMode=-1,flightSince;private boolean descending;private RawAnimation flightRaw;
 public Zelvadia(EntityType<? extends Monster> type,Level level){super(type,level,400);}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,450).add(Attributes.ATTACK_DAMAGE,11).add(Attributes.ARMOR,6).add(Attributes.MOVEMENT_SPEED,.3).add(Attributes.FLYING_SPEED,.6).add(Attributes.FOLLOW_RANGE,40).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(STATE,GROUND);}
 private int state(){return entityData.get(STATE);}
 /** Any state change drops the current attack: transitions never leave a swing half done. */
 private void setState(int next){entityData.set(STATE,next);stateTicks=0;attack=null;victim=null;getNavigation().stop();}
 @Override public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.addAdditionalSaveData(tag);tag.putInt("ZelvadiaState",state());}
 /* sleeping stays asleep; any flight or transition state restarts on the ground (the fall is harmless: fall damage is off) */
 @Override public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){super.readAdditionalSaveData(tag);entityData.set(STATE,tag.getInt("ZelvadiaState")==SLEEP?SLEEP:GROUND);}
 @Override public String asset(){return "zelvadia";}
 @Override protected int deathTicks(){return 102;}
 @Override protected String[] triggers(){return new String[]{"bite","tail_swipe","roar","ether_breath","dodge_air","hurt","hurt_air","alert_scan","tail_flick"};}
 @Override protected int length(String name){return LENGTH.getOrDefault(name,30);}
 @Override protected boolean allowMove(){return state()==GROUND;}
 @Override protected RawAnimation base(boolean moving){
  var delta=getDeltaMovement();var play=RawAnimation.begin();
  return switch(state()){
   case SLEEP->play.then("go_to_sleep",Animation.LoopType.PLAY_ONCE).thenLoop("sleep");
   case WAKE->play.thenPlay("wake_up");
   case TAKEOFF->play.thenPlay("takeoff");
   case AIR->flight();
   case LANDING->play.thenPlay("landing");
   case DOWN_AIR->play.thenPlayAndHold("knockdown_air");
   case CRASH->play.thenPlay("crash_land");
   case STRUGGLE->play.thenLoop("struggle_ground");
   case GET_UP->play.thenPlay("get_up");
   default->play.thenLoop(moving?(horizontalSpeed()>.18?"run":"walk"):"idle");
  };
 }
 /* speeds in blocks per tick from the positions, which the client always has */
 private double horizontalSpeed(){return Math.sqrt(Mth.square(getX()-xo)+Mth.square(getZ()-zo));}
 private RawAnimation flight(){
  double vy=getY()-yo,hs=horizontalSpeed();int want=vy<-.05||hs>.28?1:vy>.03||hs>.1?0:2;
  if(flightRaw==null||want!=flightMode&&tickCount-flightSince>=15){
   var play=RawAnimation.begin();var names=new String[]{"fly","glide","hover"};
   flightRaw=flightMode==0&&want==1?play.then("fly_to_glide",Animation.LoopType.PLAY_ONCE).thenLoop("glide"):flightMode==1&&want==0?play.then("glide_to_fly",Animation.LoopType.PLAY_ONCE).thenLoop("fly"):play.thenLoop(names[want]);
   flightMode=want;flightSince=tickCount;
  }
  return flightRaw;
 }
 @Override protected int transition(){return 7;}
 /* walk/run play faster or slower with the real speed so the feet do not slide */
 @Override protected void tune(AnimationState<BossMob> state){
  if(state()!=AIR)flightRaw=null;
  double hs=horizontalSpeed();boolean walking=state()==GROUND&&hs>.01;
  state.getController().setAnimationSpeed(walking?Mth.clamp(hs/(hs>.18?.25:.11),.6,2.2):1);
 }
 public boolean airborne(){int st=state();return st==TAKEOFF||st==AIR||st==LANDING;}
 private float yawOf(double dx,double dz){return (float)(Mth.atan2(dz,dx)*57.29578)-90;}
 /** Limited turn (degrees per tick) so the flying body never snaps. */
 private void turnTo(float yaw,float step){float y=Mth.approachDegrees(getYRot(),yaw,step);setYRot(y);setYBodyRot(y);setYHeadRot(y);}
 @Override protected void face(LivingEntity target){if(target==null)return;if(airborne())turnTo(yawOf(target.getX()-getX(),target.getZ()-getZ()),7);else super.face(target);}
 private double groundHeight(){var from=position();return getY()-level().clip(new net.minecraft.world.level.ClipContext(from,from.add(0,-48,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this)).getLocation().y;}
 /* DOWN_AIR doubles as "died in the air": die() sets it so the client picks the air death animation */
 @Override protected RawAnimation death(){return state()==DOWN_AIR?RawAnimation.begin().thenPlay("death_air_fall_start").thenPlayAndHold("death_air"):RawAnimation.begin().thenPlayAndHold("death");}
 @Override public void die(DamageSource source){setState(onGround()?GROUND:DOWN_AIR);setNoGravity(false);super.die(source);}
 @Override protected void hold(){if(state()==AIR)setDeltaMovement(getDeltaMovement().scale(.85));else super.hold();}
 @Override public boolean hurt(DamageSource source,float amount){
  if(level().isClientSide)return super.hurt(source,amount);
  int before=state();float health=getHealth();
  boolean hurt=super.hurt(source,before==STRUGGLE?amount*1.25f:amount);
  if(!hurt||!isAlive())return hurt;
  if(before==SLEEP){setState(WAKE);if(source.getEntity() instanceof LivingEntity living)setTarget(living);}
  recent.add(new float[]{tickCount,health-getHealth()});recent.removeIf(h->tickCount-h[0]>60);
  float total=0;for(var h:recent)total+=h[1];
  if(before==AIR&&total>=getMaxHealth()*.12f){recent.clear();setState(DOWN_AIR);setNoGravity(false);}
  else if(attack==null&&hurtAnimCd==0&&(before==GROUND||before==AIR)){
   hurtAnimCd=30;
   if(before==AIR&&dodgeCd==0&&random.nextInt(4)==0){dodgeCd=100;victim=getTarget();begin("dodge_air");var side=Vec3.directionFromRotation(0,getYRot()+90).scale(random.nextBoolean()?.8:-.8);setDeltaMovement(side.x,.1,side.z);}
   else triggerAnim("main",before==AIR?"hurt_air":"hurt");
  }
  return hurt;
 }
 @Override protected void step(){
  if(airCd>0)airCd--;if(swipeCd>0)swipeCd--;if(roarCd>0)roarCd--;if(breathCd>0)breathCd--;if(dodgeCd>0)dodgeCd--;if(hurtAnimCd>0)hurtAnimCd--;
  int st=state();stateTicks++;var target=getTarget();
  int next=ZelvadiaFlow.next(st,stateTicks,onGround(),target!=null&&target.isAlive(),airLimit,stuck);
  /* before the landing animation starts she glides down to ~4 blocks above the floor, so touchdown matches the animation; bounded to 160 ticks */
  boolean wants=st==AIR&&next==LANDING;descending=wants&&descendTicks<160&&groundHeight()>4.5;if(wants)descendTicks++;else descendTicks=0;if(descending)next=st;
  if(next!=st){setState(next);st=next;switch(next){case AIR->{airLimit=300+random.nextInt(120);stuck=0;lastPos=position();}case CRASH->crash();case GROUND->{airCd=300+random.nextInt(200);noTarget=0;}default->{}}}
  boolean fly=st==TAKEOFF||st==AIR||st==LANDING;if(isNoGravity()!=fly)setNoGravity(fly);
  if(st==SLEEP||st==WAKE||st>=CRASH){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);}
  switch(st){
   case GROUND->{
    if(target==null||!target.isAlive()){if(++noTarget>600&&attack==null){setState(SLEEP);}else if(attack==null&&random.nextInt(500)==0)triggerAnim("main",random.nextBoolean()?"alert_scan":"tail_flick");}
    else noTarget=0;
   }
   case SLEEP->{setTarget(null);if(level().getNearestPlayer(getX(),getY(),getZ(),16,true)!=null)setState(WAKE);}
   case TAKEOFF->{/* the wings come down around tick 11: thrust follows a bell curve from there, with a little forward drift */var forward=Vec3.directionFromRotation(0,getYRot()).scale(stateTicks>14?.06:0);setDeltaMovement(forward.x,.2*Math.sin(Math.PI*Mth.clamp((stateTicks-10)/30f,0,1)),forward.z);}
   case AIR->air(target);
   case LANDING->setDeltaMovement(getDeltaMovement().x*.85,onGround()?0:-Mth.clamp(groundHeight()*.1+.03,.03,.22),getDeltaMovement().z*.85);
   default->{}
  }
 }
 private void air(LivingEntity target){
  if(attack!=null)return;
  var delta=getDeltaMovement();
  if(descending||target==null){setDeltaMovement(delta.x*.92,Mth.lerp(.1,delta.y,-Mth.clamp(groundHeight()*.06+.04,.04,.2)),delta.z*.92);if(delta.horizontalDistanceSqr()>.0025)turnTo(yawOf(delta.x,delta.z),7);return;}
  /* radius and height of the orbit drift slowly; velocity eases toward the goal (8% per tick) instead of jumping */
  angle+=.035;double t=tickCount*.01,radius=4+2*Math.sin(t*1.3),height=7+1.5*Math.sin(t*2.1+1);
  var goal=new Vec3(target.getX()+Math.cos(angle)*radius,target.getY()+height,target.getZ()+Math.sin(angle)*radius);
  var to=goal.subtract(position());double max=getAttributeValue(Attributes.FLYING_SPEED)*.5;
  var desired=to.scale(.1);if(desired.length()>max)desired=desired.normalize().scale(max);
  setDeltaMovement(delta.add(desired.subtract(delta).scale(.08)));
  if(delta.horizontalDistanceSqr()>.0025)turnTo(yawOf(delta.x,delta.z),7);else turnTo(yawOf(target.getX()-getX(),target.getZ()-getZ()),5);
  if(tickCount%20==0){stuck=to.length()>2&&position().distanceToSqr(lastPos)<.25?stuck+20:0;lastPos=position();}
 }
 @Override protected void think(){
  var target=getTarget();var config=Tuning.attack(asset());int st=state();
  if(target==null||!target.isAlive()||cooldown>0)return;
  victim=target;double distance=distanceTo(target);
  if(st==AIR){if(breathCd<=0&&distance<=BREATH_RANGE&&target.getY()+3<=getY()&&hasLineOfSight(target)){breathCd=300;begin("ether_breath");}return;}
  if(st!=GROUND)return;
  if(roarCd<=0&&distance<=config.roarRadius()){roarCd=config.roarCooldown();begin("roar");}
  else if(swipeCd<=0&&random.nextInt(3)==0&&!players(SWIPE_RADIUS).isEmpty()){swipeCd=160;begin("tail_swipe");}
  else if(distance<=config.radius())begin("bite");
  else if(airCd<=0&&random.nextInt(60)==0&&level().noCollision(this,getBoundingBox().move(0,5,0))){setState(TAKEOFF);playSound(SoundEvents.ENDER_DRAGON_FLAP,3,.7f);}
  else if(airCd<=0&&random.nextInt(60)==0)airCd=100;
 }
 @Override protected void onAttackTick(String name,int tick){
  var config=Tuning.attack(asset());
  switch(name){
   case "bite"->{if(tick==config.windup()&&victim!=null&&victim.isAlive()&&distanceToSqr(victim)<=config.radius()*config.radius()*1.3&&hasLineOfSight(victim)){hit(victim,config.multiplier(),.6);playSound(SoundEvents.RAVAGER_ATTACK,1.5f,.8f);}}
   case "tail_swipe"->{if(tick==SWIPE_IMPACT){for(var player:grounded(SWIPE_RADIUS))hit(player,.8,1);ring(ParticleTypes.SWEEP_ATTACK,SWIPE_RADIUS*.7,8);ring(ParticleTypes.POOF,SWIPE_RADIUS,24);playSound(SoundEvents.PLAYER_ATTACK_SWEEP,2,.6f);}}
   case "roar"->{if(tick==ROAR_IMPACT){playSound(SoundEvents.ENDER_DRAGON_GROWL,2.5f,.9f);for(var player:players(config.roarRadius())){player.knockback(.7,getX()-player.getX(),getZ()-player.getZ());player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,config.roarSeconds()*20,0));}ring(ParticleTypes.CLOUD,config.roarRadius(),48);}}
   case "ether_breath"->{if(tick>=26&&tick<=38&&tick%4==2)breath();}
   default->{}
  }
 }
 private void breath(){
  var origin=getEyePosition();
  var aim=victim!=null&&victim.isAlive()?victim.getBoundingBox().getCenter().subtract(origin).normalize():Vec3.directionFromRotation(30,getYRot());
  playSound(SoundEvents.ENDER_DRAGON_SHOOT,2,.8f);
  var end=level().clip(new net.minecraft.world.level.ClipContext(origin,origin.add(aim.scale(BREATH_RANGE)),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this)).getLocation();
  double reach=end.subtract(origin).length();
  for(double d=1;d<=reach;d+=1.2){var p=origin.add(aim.scale(d));burst(ParticleTypes.END_ROD,p.x,p.y,p.z,4,.1+d*.05,.03);burst(ParticleTypes.DRAGON_BREATH,p.x,p.y,p.z,2,.2+d*.04,.02);}
  for(var player:players(BREATH_RANGE+2)){var v=player.getBoundingBox().getCenter().subtract(origin);if(v.length()<=BREATH_RANGE&&v.normalize().dot(aim)>=.85&&level().clip(new net.minecraft.world.level.ClipContext(origin,player.getBoundingBox().getCenter(),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this)).getType()==net.minecraft.world.phys.HitResult.Type.MISS)hit(player,.6,0);}
 }
 private void crash(){
  playSound(SoundEvents.RAVAGER_STUNNED,2,.5f);
  for(var player:grounded(SWIPE_RADIUS))hit(player,.5,1);
  ring(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.DIRT.defaultBlockState()),SWIPE_RADIUS,32);ring(ParticleTypes.POOF,SWIPE_RADIUS*.6,16);
 }
}
