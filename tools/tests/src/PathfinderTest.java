import net.minecraft.core.BlockPos;
import net.nexoria.client.core.Pathfinder;
import java.util.*;
public class PathfinderTest {
  enum T { AIR, STONE, LADDER, WATER, LAVA }
  static class World implements Pathfinder.Terrain {
    Map<Long,T> m = new HashMap<>(); T dflt = T.AIR;
    void set(int x,int y,int z,T t){ m.put(new BlockPos(x,y,z).asLong(), t); }
    T at(BlockPos p){ return m.getOrDefault(p.asLong(), dflt); }
    public boolean passable(BlockPos p, boolean swim){ T t=at(p); return t==T.AIR||t==T.LADDER||(t==T.WATER&&swim); }
    public boolean floor(BlockPos p, boolean swim){ T t=at(p); return t==T.STONE||(t==T.WATER&&swim); }
    public boolean climbable(BlockPos p){ return at(p)==T.LADDER; }
    public boolean water(BlockPos p){ return at(p)==T.WATER; }
    void ground(int x0,int x1,int z0,int z1,int y){ for(int x=x0;x<=x1;x++) for(int z=z0;z<=z1;z++) set(x,y,z,T.STONE); }
  }
  static int fails=0;
  static void check(String name, boolean ok, String info){ System.out.println((ok?"PASS ":"FAIL ")+name+"  "+info); if(!ok) fails++; }
  static boolean valid(World w, BlockPos start, List<BlockPos> path){ // every cell on the path must be a legal place to stand
    for (BlockPos p: path) { if(!w.passable(p,true)||!w.passable(p.above(),true)) return false; } return true; }
  static int maxStep(BlockPos start, List<BlockPos> path){ int m=0; BlockPos prev=start; for(BlockPos p:path){ m=Math.max(m,Math.max(Math.abs(p.getX()-prev.getX()),Math.abs(p.getZ()-prev.getZ()))); prev=p;} return m; }
  public static void main(String[] a){
    // 1 open flat ground
    World w=new World(); w.ground(-5,20,-10,10,0); BlockPos s=new BlockPos(0,1,0), g=new BlockPos(8,1,5);
    var r=Pathfinder.find(w,s,g,5000,true,3);
    check("flat ground, diagonal shortcut", r.complete()&&r.path().size()<=8&&valid(w,s,r.path()), "len="+r.path().size()+" (straight would be 13 steps)");
    // 2 wall with a gap far away
    w=new World(); w.ground(-5,20,-12,12,0); for(int z=-10;z<=9;z++) for(int y=1;y<=3;y++) w.set(4,y,z,T.STONE);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(8,1,0),20000,true,3);
    boolean around=r.complete()&&r.path().stream().anyMatch(p->p.getZ()>=10||p.getZ()<=-11);
    check("walks around a long wall", around&&valid(w,s,r.path()), "len="+r.path().size());
    // 3 step up 1 block
    w=new World(); w.ground(-5,2,-3,3,0); w.ground(3,10,-3,3,1);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(8,2,0),5000,true,3);
    check("steps up onto a 1-block ledge", r.complete()&&r.path().stream().anyMatch(p->p.getY()==2), "len="+r.path().size());
    // 4 drop of 2
    w=new World(); w.ground(-5,2,-3,3,0); w.ground(3,10,-3,3,-2);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(8,-1,0),5000,true,3);
    check("drops down 2 blocks", r.complete()&&r.path().stream().anyMatch(p->p.getY()==-1), "len="+r.path().size());
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(8,-1,0),5000,true,1);
    check("refuses a 2-block drop when max drop is 1", !r.complete(), "complete="+r.complete());
    // 5 gap of 1 and of 2, and of 3
    for (int gap=1; gap<=3; gap++) {
      w=new World(); w.ground(-5,2,-3,3,0); w.ground(3+gap,12,-3,3,0);
      r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(10,1,0),8000,true,3);
      boolean jumped=r.complete()&&maxStep(new BlockPos(0,1,0),r.path())==gap+1;
      check("gap of "+gap+(gap<=2?" is jumped":" is NOT crossed"), gap<=2?jumped:!r.complete(), "maxStep="+maxStep(new BlockPos(0,1,0),r.path())+" complete="+r.complete());
    }
    // 6 ladder up a 6-high wall
    w=new World(); w.ground(-5,12,-3,3,0); for(int y=1;y<=6;y++) for(int z=-3;z<=3;z++) w.set(4,y,z,T.STONE);
    w.ground(5,10,-3,3,6); for(int y=1;y<=6;y++) w.set(3,y,0,T.LADDER);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(8,7,0),20000,true,3);
    check("climbs a ladder over a wall", r.complete()&&r.path().stream().anyMatch(p->p.getY()>=6), "len="+r.path().size());
    // 7 enclosed goal
    w=new World(); w.ground(-5,12,-6,6,0); for(int x=7;x<=9;x++) for(int z=-1;z<=1;z++) for(int y=1;y<=3;y++) if(!(x==8&&z==0)) w.set(x,y,z,T.STONE);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(8,1,0),5000,true,3);
    check("walled-in goal gives a partial path to the nearest spot", !r.complete()&&!r.path().isEmpty(), "len="+r.path().size()+" end="+(r.path().isEmpty()?"-":r.path().get(r.path().size()-1)));
    // 8 lava on the straight line
    w=new World(); w.ground(-5,20,-8,8,0); for(int x=3;x<=5;x++) for(int z=-6;z<=6;z++) { w.set(x,0,z,T.LAVA); }
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(9,1,0),20000,true,3);
    final World lw=w; boolean onLava=r.path().stream().anyMatch(p->lw.at(p.below())==T.LAVA);
    check("walks around a lava river instead of over it", !onLava&&r.complete(), "complete="+r.complete()+" len="+r.path().size());
    // 8b lava river that spans the whole area: no safe way across
    w=new World(); w.ground(-5,20,-8,8,0); for(int x=3;x<=5;x++) for(int z=-8;z<=8;z++) w.set(x,0,z,T.LAVA);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(9,1,0),20000,true,3);
    final World lw2=w; boolean onLava2=r.path().stream().anyMatch(p->lw2.at(p.below())==T.LAVA);
    check("never stands over lava when the river can't be crossed", !onLava2&&!r.complete(), "complete="+r.complete());
    // 9 water crossing needs swimming
    w=new World(); w.ground(-5,2,-3,3,0); w.ground(8,14,-3,3,0); for(int x=3;x<=7;x++) for(int z=-3;z<=3;z++){ w.set(x,0,z,T.WATER); w.set(x,-1,z,T.STONE);} 
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(12,1,0),10000,true,3);
    check("swims across water when allowed", r.complete(), "len="+r.path().size());
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(12,1,0),10000,false,3);
    check("does not cross water when swimming is off", !r.complete(), "complete="+r.complete());
    // 10 budget
    w=new World(); w.ground(-5,300,-50,50,0);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(250,1,0),200,true,3);
    check("small budget returns a partial path toward the goal", !r.complete()&&!r.path().isEmpty()&&r.path().get(r.path().size()-1).getX()>0, "len="+r.path().size());
    // 11 speed on a big open field
    w=new World(); w.ground(-60,60,-60,60,0);
    long t=System.nanoTime(); r=Pathfinder.find(w,new BlockPos(-50,1,-50),new BlockPos(50,1,50),60000,true,3); long ms=(System.nanoTime()-t)/1_000_000;
    check("100x100 open field is fast", r.complete()&&ms<1500, "ms="+ms+" len="+r.path().size());
    // 12 diagonal corner clipping
    w=new World(); w.ground(-5,5,-5,5,0); w.set(1,1,0,T.STONE); w.set(1,2,0,T.STONE); w.set(0,1,1,T.STONE); w.set(0,2,1,T.STONE);
    r=Pathfinder.find(w,new BlockPos(0,1,0),new BlockPos(2,1,2),2000,true,3);
    boolean clipped=false; BlockPos prev=new BlockPos(0,1,0); for(BlockPos p:r.path()){ if(prev.getX()==0&&prev.getZ()==0&&p.getX()==1&&p.getZ()==1) clipped=true; prev=p; }
    check("does not squeeze diagonally between two pillars", !clipped, "path="+r.path());
    System.out.println(fails==0? "ALL PASSED":"FAILURES: "+fails); if (fails != 0) System.exit(1);
  }
}
