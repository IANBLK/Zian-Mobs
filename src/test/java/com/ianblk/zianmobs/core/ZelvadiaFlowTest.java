package com.ianblk.zianmobs.core;
import static com.ianblk.zianmobs.core.ZelvadiaFlow.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class ZelvadiaFlowTest{
 /** Runs the machine tick by tick with a hostile world (never on the ground, target always alive, never stuck) and returns the ticks needed to reach GROUND. */
 private static int ticksToGround(int start,int airLimit,boolean landsWhenDescending){
  int state=start,ticks=0,total=0;
  while(state!=GROUND){
   total++;ticks++;
   int next=next(state,ticks,landsWhenDescending&&(state==LANDING||state==DOWN_AIR),true,airLimit,0);
   if(next!=state){state=next;ticks=0;}
   assertTrue(total<5000,"state machine never returns to the ground from "+start);
  }
  return total;
 }
 @Test void airAlwaysEndsLandingEvenIfTheWorldNeverTouchesTheGround(){
  for(int limit:new int[]{300,419})assertTrue(ticksToGround(AIR,limit,false)<=limit+LANDING_MAX+1);
 }
 @Test void airLandsWhenTheTargetIsLostOrTheFlightIsStuck(){
  assertEquals(LANDING,next(AIR,5,false,false,400,0));
  assertEquals(LANDING,next(AIR,5,false,true,400,STUCK_LIMIT));
  assertEquals(AIR,next(AIR,5,false,true,400,STUCK_LIMIT-20));
 }
 @Test void knockdownChainAlwaysRecoversAndTheAirDeathHasNoStateToWaitFor(){
  assertTrue(ticksToGround(DOWN_AIR,0,false)<=DOWN_MAX+1+CRASH_TICKS+STRUGGLE_TICKS+GET_UP_TICKS);
  assertTrue(ticksToGround(DOWN_AIR,0,true)<=1+CRASH_TICKS+STRUGGLE_TICKS+GET_UP_TICKS);
  /* a death in the air sets DOWN_AIR and BossMob.tickDeath removes the body after a fixed tick count: the flow never keeps it alive */
  assertEquals(DOWN_AIR,next(DOWN_AIR,3,false,true,0,0));
 }
 @Test void everyTimedStateTerminates(){
  for(int s:new int[]{WAKE,TAKEOFF,AIR,LANDING,DOWN_AIR,CRASH,STRUGGLE,GET_UP})assertTrue(ticksToGround(s,300,false)>0);
  assertEquals(SLEEP,next(SLEEP,9999,true,true,0,0));assertEquals(GROUND,next(GROUND,9999,true,true,0,0));
 }
}
