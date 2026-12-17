package com.ianblk.zianmobs;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import software.bernie.geckolib.animation.RawAnimation;

/** Frostmaw, Alpha Yeti: two alternating melee swings and, every ~20 s, a ground pound that slows everyone around it. */
public final class Frostmaw extends BossMob {
 /* impact ticks from the keyframes: attack_1 1.05 s (Tuning windup), attack_2 0.95 s, special 2.4 s */
 private static final Map<String,Integer> LENGTH=Map.of("attack_1",44,"attack_2",38,"special",80);
 private static final int SECOND_SWING=19,POUND=48;
 private boolean second;private int specialCd=200;
 public Frostmaw(EntityType<? extends Monster> type,Level level){super(type,level,300);}
 public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,400).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.ARMOR,8).add(Attributes.MOVEMENT_SPEED,.27).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.8);}
 @Override public String asset(){return "frostmaw";}
 @Override protected int deathTicks(){return 74;}
 @Override protected String[] triggers(){return new String[]{"attack_1","attack_2","special"};}
 @Override protected int length(String name){return LENGTH.getOrDefault(name,44);}
 @Override protected RawAnimation base(boolean moving){return RawAnimation.begin().thenLoop(moving?"walk":"idle");}
 @Override protected void step(){if(specialCd>0)specialCd--;}
 @Override protected void think(){
  var target=getTarget();var config=Tuning.attack(asset());
  if(target==null||!target.isAlive()||cooldown>0)return;
  victim=target;double distance=distanceTo(target);
  if(specialCd<=0&&distance<=config.roarRadius()+1){specialCd=config.roarCooldown();begin("special");}
  else if(distance<=config.radius()){begin(second?"attack_2":"attack_1");second=!second;}
 }
 @Override protected void onAttackTick(String name,int tick){
  var config=Tuning.attack(asset());
  if(name.equals("special")){if(tick==POUND)pound(config);return;}
  if(tick==(name.equals("attack_1")?config.windup():SECOND_SWING)&&victim!=null&&victim.isAlive()&&distanceToSqr(victim)<=config.radius()*config.radius()*1.3&&hasLineOfSight(victim)){hit(victim,config.multiplier(),.8);playSound(SoundEvents.IRON_GOLEM_ATTACK,1.2f,.6f);}
 }
 private void pound(Tuning.Attack config){
  playSound(SoundEvents.RAVAGER_STUNNED,2,.6f);
  for(var player:grounded(config.roarRadius())){hit(player,.8,1);player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,config.roarSeconds()*20,1));}
  ring(ParticleTypes.SNOWFLAKE,config.roarRadius(),48);ring(ParticleTypes.SNOWFLAKE,config.roarRadius()*.5,24);ring(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.ICE.defaultBlockState()),config.roarRadius(),36);ring(ParticleTypes.POOF,config.roarRadius()*.7,18);
 }
}
