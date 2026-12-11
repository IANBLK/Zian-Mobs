package com.ianblk.zianmobs.core;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.ianblk.zianmobs.core.Definitions.Point;
import java.util.List;

class ZoneFitTest {
 @Test void sizeOfRadiiMatchesTheRealBoundsAndRequireRoom(){
  for(int[] r:new int[][]{{8,8,4,2},{8,3,3,1},{1,64,1,0}}){
   var b=CenteredZone.bounds(new Point(10,64,10,0),r[0],r[1],r[2],r[3]);var s=ZoneFit.ofRadii(r[0],r[1],r[2],r[3]);
   assertEquals(ZoneFit.height(b.first().y(),b.second().y()),s.height());
   assertEquals(ZoneFit.width(b.first().x(),b.first().z(),b.second().x(),b.second().z()),Math.min(s.x(),s.z()));
  }
  var s=ZoneFit.ofRadii(8,8,3,1);assertEquals(17,s.x());assertEquals(17,s.z());assertEquals(5,s.height());
 }
 @Test void fitsAtTheLimitAndFailsJustOver(){
  assertTrue(ZoneFit.fits(5.0,2,5.0,17));assertFalse(ZoneFit.fits(5.01,2,5.0,17));assertFalse(ZoneFit.fits(2,17.5,5,17));
 }
 @Test void firstMisfitSaysWhetherItIsHeightOrWidth(){
  var rooms=List.of(new ZoneFit.Room("A",8,20),new ZoneFit.Room("B",5,20),new ZoneFit.Room("C",5,3));
  var tall=ZoneFit.first(rooms,6.0,1.0);assertEquals("B",tall.name());assertTrue(tall.tall());assertEquals(6.0,tall.mob());assertEquals(5.0,tall.room());
  var wide=ZoneFit.first(List.of(new ZoneFit.Room("C",5,3)),2,3.5);assertFalse(wide.tall());assertEquals(3.0,wide.room());
  assertNull(ZoneFit.first(rooms,1,1));assertNull(ZoneFit.first(List.of(),99,99));
 }
}
